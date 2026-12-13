package dev.frost819.newbv.app.viewmodel.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.frost819.newbv.app.ui.state.search.SearchResultItem
import dev.frost819.newbv.app.ui.state.search.SearchResultUiState
import dev.frost819.newbv.app.ui.state.search.TypedSearchResult
import dev.frost819.newbv.biliapi.entity.ApiType
import dev.frost819.newbv.biliapi.repositories.SearchFilterDuration
import dev.frost819.newbv.biliapi.repositories.SearchFilterOrderType
import dev.frost819.newbv.biliapi.repositories.SearchRepository
import dev.frost819.newbv.biliapi.repositories.SearchType
import dev.frost819.newbv.biliapi.repositories.SearchTypePage
import dev.frost819.newbv.biliapi.repositories.SearchTypeResult
import dev.frost819.newbv.core.log.Loggers
import dev.frost819.newbv.data.datastore.Prefs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import dev.frost819.newbv.data.datastore.ApiType as DataApiType

/**
 * 搜索结果页 ViewModel。
 *
 * 管理 5 类搜索结果（视频/番剧/影视/用户/直播间）的加载、分页、筛选。
 *
 * 搜索关键词由导航路由 [dev.frost819.newbv.app.ui.navigation.SearchResultRoute] 经
 * [SavedStateHandle] 传入，在初始化时自动加载。ViewModel 在导航返回时被保留，
 * 因此从详情页返回不会重复加载。
 *
 * @param searchRepository 搜索数据仓库
 * @param savedStateHandle 导航参数（keyword）
 */
@HiltViewModel
class SearchResultViewModel
    @Inject
    constructor(
        private val searchRepository: SearchRepository,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val logger = Loggers.get("SearchResultViewModel")

        /** 路由传入的搜索关键词。 */
        private val routeKeyword: String = savedStateHandle.get<String>("keyword").orEmpty()

        /** 路由传入的初始结果类型（httpTypeParam），默认视频。 */
        private val routeType: String = savedStateHandle.get<String>("type").orEmpty()
        private val initialType: SearchType =
            SearchType.entries.firstOrNull { it.httpTypeParam == routeType } ?: SearchType.Video

        companion object {
            private const val LOAD_TIMEOUT_MS = 10_000L

            /** 失败后的自动重试次数（总尝试 = 1 + 该值）。 */
            private const val MAX_RETRIES = 2

            /**
             * 重试时的超时。
             *
             * 比首次短：首屏已经在等，重试再等满 10s 会让"卡住"更明显；
             * 且 B 站搜索的偶发失败多是快速返回 412/风控，等太久没有意义。
             */
            private const val RETRY_TIMEOUT_MS = 6_000L

            /** 退避基数：300ms、600ms。 */
            private const val RETRY_BASE_DELAY_MS = 300L
        }

        private val _uiState = MutableStateFlow(SearchResultUiState(activeType = initialType))
        val uiState = _uiState.asStateFlow()

        init {
            if (routeKeyword.isNotBlank()) {
                search(routeKeyword)
            }
        }

        /**
         * 设置搜索关键词并启动搜索。
         *
         * 重置所有分页和结果，对 4 种类型并行加载第一页。
         */
        fun search(keyword: String) {
            _uiState.update {
                it.copy(
                    keyword = keyword,
                    results =
                        SearchType.entries.associateWith { type ->
                            TypedSearchResult(type = type)
                        },
                )
            }
            SearchType.entries.forEach { loadMore(it) }
        }

        /**
         * 切换当前激活的搜索类型 Tab。
         */
        fun switchType(type: SearchType) {
            _uiState.update { it.copy(activeType = type) }
            val result = _uiState.value.results[type] ?: return
            if (result.items.isEmpty() && !result.isLoading && result.hasMore) {
                loadMore(type)
            }
        }

        /**
         * 加载更多数据。
         *
         * 若当前类型正在加载或已无更多数据，则跳过。
         */
        fun loadMore(type: SearchType) {
            val state = _uiState.value
            val keyword = state.keyword
            if (keyword.isBlank()) return

            val result = state.results[type] ?: return
            if (result.isLoading || !result.hasMore) return

            updateResult(type) { it.copy(isLoading = true, error = false) }

            viewModelScope.launch {
                runCatching {
                    searchWithRetry(
                        keyword = keyword,
                        type = type,
                        page = result.page,
                        order = state.selectedOrder,
                        duration = state.selectedDuration,
                        preferApiType = if (Prefs.apiType == DataApiType.App) ApiType.App else ApiType.Web,
                    )
                }.onSuccess { searchResult ->
                    val newItems =
                        when (type) {
                            SearchType.Video -> searchResult.videos.map { SearchResultItem.VideoItem(it) }
                            SearchType.MediaBangumi, SearchType.MediaFt ->
                                searchResult.pgcs.map {
                                    SearchResultItem.PgcItem(
                                        it,
                                    )
                                }
                            SearchType.BiliUser -> searchResult.users.map { SearchResultItem.UserItem(it) }
                            SearchType.LiveRoom -> searchResult.liveRooms.map { SearchResultItem.LiveRoomItem(it) }
                        }
                    updateResult(type) {
                        val existingIds =
                            it.items
                                .mapNotNull { item ->
                                    when (item) {
                                        is SearchResultItem.VideoItem -> "v_${item.video.aid}"
                                        is SearchResultItem.PgcItem -> "p_${item.pgc.seasonId}"
                                        is SearchResultItem.UserItem -> "u_${item.user.mid}"
                                        is SearchResultItem.LiveRoomItem -> "l_${item.room.roomId}"
                                    }
                                }.toSet()
                        val dedupedNewItems =
                            newItems.filter { item ->
                                val key =
                                    when (item) {
                                        is SearchResultItem.VideoItem -> "v_${item.video.aid}"
                                        is SearchResultItem.PgcItem -> "p_${item.pgc.seasonId}"
                                        is SearchResultItem.UserItem -> "u_${item.user.mid}"
                                        is SearchResultItem.LiveRoomItem -> "l_${item.room.roomId}"
                                    }
                                key !in existingIds
                            }
                        // hasMore 由 Repository 根据 API 返回的 numPages 判断
                        val hasMore = searchResult.hasMore && dedupedNewItems.isNotEmpty()
                        it.copy(
                            items = it.items + dedupedNewItems,
                            page = searchResult.page,
                            isLoading = false,
                            hasMore = hasMore,
                            error = false,
                        )
                    }
                    logger.info {
                        "Loaded search result: type=$type, new=${newItems.size}, total=${result.items.size + newItems.size}"
                    }
                }.onFailure { e ->
                    if (e is CancellationException && e !is TimeoutCancellationException) {
                        throw e
                    }
                    logger.warn { "Failed to load search result: type=$type, $e" }
                    updateResult(type) { it.copy(isLoading = false, error = true) }
                }
            }
        }

        /**
         * 带自动重试的搜索请求。
         *
         * 动机：B 站搜索接口存在偶发失败（风控 412、瞬时超时）。实测首次搜索常常
         * 直接失败、原地再点一次就好 —— 对用户来说就是"卡住不动"。
         * 把这一次"手动重试"自动化，并在重试时缩短超时以便尽快出结果。
         *
         * 只重试到上限为止，最终失败仍走原有错误态（页面底部有重试入口）。
         * 取消（离开页面/切换关键词）一律直接抛出，不消耗重试次数。
         */
        private suspend fun searchWithRetry(
            keyword: String,
            type: SearchType,
            page: SearchTypePage,
            order: SearchFilterOrderType,
            duration: SearchFilterDuration,
            preferApiType: ApiType,
        ): SearchTypeResult {
            var attempt = 0
            while (true) {
                val timeoutMs = if (attempt == 0) LOAD_TIMEOUT_MS else RETRY_TIMEOUT_MS
                try {
                    return withTimeout(timeoutMs) {
                        searchRepository.searchType(
                            keyword = keyword,
                            type = type,
                            tid = null,
                            order = order,
                            duration = duration,
                            page = page,
                            preferApiType = preferApiType,
                        )
                    }
                } catch (e: CancellationException) {
                    // 超时也是 CancellationException，但它代表"这次尝试失败"，可以重试
                    if (e !is TimeoutCancellationException) throw e
                    if (attempt >= MAX_RETRIES) throw e
                } catch (e: Throwable) {
                    if (attempt >= MAX_RETRIES) throw e
                }
                val retryIndex = attempt + 1
                val backoffMs = RETRY_BASE_DELAY_MS * (1L shl attempt)
                logger.warn { "Search $type failed, retry $retryIndex/$MAX_RETRIES in ${backoffMs}ms" }
                delay(backoffMs)
                attempt = retryIndex
            }
        }

        /**
         * 更新筛选条件并重新搜索。
         */
        fun updateFilter(
            order: SearchFilterOrderType,
            duration: SearchFilterDuration,
        ) {
            _uiState.update {
                it.copy(selectedOrder = order, selectedDuration = duration, showFilter = false)
            }
            search(_uiState.value.keyword)
        }

        /** 显示/隐藏筛选弹窗。 */
        fun toggleFilter(show: Boolean) {
            _uiState.update { it.copy(showFilter = show) }
        }

        private fun updateResult(
            type: SearchType,
            block: (TypedSearchResult) -> TypedSearchResult,
        ) {
            _uiState.update { state ->
                val current = state.results[type] ?: return@update state
                state.copy(results = state.results.toMutableMap().apply { put(type, block(current)) })
            }
        }
    }
