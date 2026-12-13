package dev.frost819.newbv.app.viewmodel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.frost819.newbv.app.data.AccountRepositoryImpl
import dev.frost819.newbv.app.data.filter.ContentFilter
import dev.frost819.newbv.biliapi.entity.home.RecommendPage
import dev.frost819.newbv.biliapi.entity.rank.PopularVideoPage
import dev.frost819.newbv.biliapi.entity.ugc.UgcItem
import dev.frost819.newbv.biliapi.entity.user.DynamicVideo
import dev.frost819.newbv.biliapi.entity.user.FollowedUser
import dev.frost819.newbv.biliapi.repositories.RecommendVideoRepository
import dev.frost819.newbv.biliapi.repositories.UserRepository
import dev.frost819.newbv.core.log.Loggers
import dev.frost819.newbv.data.datastore.Prefs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import dev.frost819.newbv.biliapi.entity.ApiType as BiliApiType
import dev.frost819.newbv.data.datastore.ApiType as DataApiType

/** 网络请求超时时间（毫秒）。 */
private const val LOAD_TIMEOUT_MS = 10_000L

/** 关注列表超时（毫秒）：需分页拉全量，比普通列表更宽松。 */
private const val FOLLOW_LOAD_TIMEOUT_MS = 30_000L

/**
 * 首页 Tab 状态。
 */
data class HomeUiState(
    val recommendItems: List<UgcItem> = emptyList(),
    val recommendLoading: Boolean = false,
    val recommendHasMore: Boolean = true,
    val recommendError: Boolean = false,
    val popularItems: List<UgcItem> = emptyList(),
    val popularLoading: Boolean = false,
    val popularHasMore: Boolean = true,
    val popularError: Boolean = false,
    val dynamicItems: List<DynamicVideo> = emptyList(),
    val dynamicLoading: Boolean = false,
    val dynamicHasMore: Boolean = true,
    val dynamicError: Boolean = false,
    /** 当前登录用户的完整关注列表（含头像），供动态页左侧 UP 面板使用。 */
    val followedUsers: List<FollowedUser> = emptyList(),
    val followedLoading: Boolean = false,
    val followedError: Boolean = false,
    val isLogin: Boolean = false,
    val currentUid: Long = 0L,
)

/**
 * 首页 ViewModel。
 *
 * 管理推荐、热门、动态三个 Tab 的数据加载、分页、刷新。
 * 使用 [StateFlow] 暴露状态，UI 通过 [uiState] 观察。
 *
 * @property recommendVideoRepository 推荐/热门数据仓库。
 * @property userRepository 动态数据仓库。
 * @property accountRepository 账户仓库（监听登录状态变化）。
 */
@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val recommendVideoRepository: RecommendVideoRepository,
        private val userRepository: UserRepository,
        private val accountRepository: AccountRepositoryImpl,
    ) : ViewModel() {
        private val logger = Loggers.get("HomeViewModel")

        /** 将 data 层 ApiType 映射为 bili-api 层 ApiType。 */
        private fun prefApiType(): BiliApiType =
            when (Prefs.apiType) {
                DataApiType.Web -> BiliApiType.Web
                DataApiType.App -> BiliApiType.App
            }

        private val _uiState = MutableStateFlow(HomeUiState())
        val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

        private var recommendNextPage = RecommendPage()
        private var popularNextPage = PopularVideoPage()
        private var dynamicCurrentPage = 0
        private var dynamicHistoryOffset: String? = null
        private var dynamicUpdateBaseline: String? = null

        init {
            _uiState.update { it.copy(isLogin = Prefs.isLogin) }
            loadRecommend()
            loadPopular()
            if (Prefs.isLogin) {
                loadDynamic()
                loadFollowedUsers()
            }

            viewModelScope.launch {
                accountRepository.uiState
                    .map { it.uid to it.isLogin }
                    .distinctUntilChanged()
                    .collect { (uid, isLogin) ->
                        if (isLogin != _uiState.value.isLogin) {
                            updateLoginState(isLogin)
                        } else if (isLogin && uid != 0L && uid != _uiState.value.currentUid) {
                            onUserSwitched(uid)
                        }
                    }
            }
        }

        /**
         * 加载推荐视频。
         *
         * 列表为空时视为首次加载，连续请求直到 >= 24 条或达到 3 次上限；
         * 列表非空时视为加载更多，只请求一页。
         *
         * 每页请求使用独立的 [LOAD_TIMEOUT_MS] 超时：首次补齐首屏时某一页超时
         * 不应导致已加载的数据被标记为失败（避免"部分列表 + 报错"）。仅当列表
         * 最终为空时才置 [HomeUiState.recommendError]。
         */
        fun loadRecommend() {
            viewModelScope.launch {
                val current = _uiState.value
                if (current.recommendLoading) return@launch

                _uiState.update { it.copy(recommendLoading = true, recommendError = false) }

                // 首次加载（列表为空）需要连续请求补齐首屏；已有数据时每次只追加一页，
                val isFirstLoad = current.recommendItems.isEmpty()
                val maxLoadCount = if (isFirstLoad) 3 else 1
                var loadCount = 0
                var failed = false
                while (loadCount < maxLoadCount) {
                    val data =
                        try {
                            withTimeout(LOAD_TIMEOUT_MS) {
                                recommendVideoRepository.getRecommendVideos(
                                    page = recommendNextPage,
                                    preferApiType = prefApiType(),
                                )
                            }
                        } catch (error: TimeoutCancellationException) {
                            logger.error(error) { "Load recommend videos timeout" }
                            failed = true
                            break
                        } catch (error: CancellationException) {
                            // 非超时的取消（如 ViewModel cleared）必须重新抛出，否则破坏取消机制
                            throw error
                        } catch (error: Throwable) {
                            logger.error(error) { "Failed to load recommend videos" }
                            failed = true
                            break
                        }

                    recommendNextPage = data.nextPage
                    if (data.items.isEmpty()) {
                        _uiState.update { it.copy(recommendHasMore = false) }
                        break
                    }
                    // 本地内容过滤（关键词/正则/屏蔽 UP）：命中的条目不进入列表。
                    // 若整页都被过滤，首屏需要继续翻页补齐，否则用户会看到空推荐区；
                    // 非首屏（用户已在下滑）则直接结束本次，等下次触底再取。
                    val visibleItems =
                        data.items.filterNot { ContentFilter.blockTitle(it.title, it.authorMid ?: 0L) }
                    if (visibleItems.isEmpty()) {
                        loadCount++
                        if (!isFirstLoad) break
                        continue
                    }
                    _uiState.update {
                        it.copy(recommendItems = it.recommendItems + visibleItems)
                    }
                    loadCount++
                    if (!isFirstLoad || _uiState.value.recommendItems.size >= 24) break
                }

                // 首屏补齐过程中某一页失败时保留已加载内容，同时把错误交给底部提示重试。
                // 不再静默停止：App 接口过滤卡片后列表可能偏短，用户会看到「加载不完整」
                // 却没有任何可操作提示（issue #285）。
                _uiState.update { it.copy(recommendLoading = false, recommendError = failed) }
            }
        }

        /**
         * 清空推荐数据并重新加载。
         */
        fun refreshRecommend() {
            recommendNextPage = RecommendPage()
            _uiState.update {
                it.copy(recommendItems = emptyList(), recommendHasMore = true, recommendError = false)
            }
            loadRecommend()
        }

        /**
         * 加载更多热门视频。
         *
         * 超过 [LOAD_TIMEOUT_MS] 未返回时标记为加载失败。
         */
        fun loadPopular() {
            viewModelScope.launch {
                val current = _uiState.value
                if (current.popularLoading) return@launch

                _uiState.update { it.copy(popularLoading = true, popularError = false) }

                runCatching {
                    withTimeout(LOAD_TIMEOUT_MS) {
                        val data =
                            recommendVideoRepository.getPopularVideos(
                                page = popularNextPage,
                                preferApiType = prefApiType(),
                            )
                        popularNextPage = data.nextPage
                        _uiState.update {
                            it.copy(
                                popularItems = it.popularItems + data.list,
                                popularHasMore = !data.noMore,
                            )
                        }
                    }
                }.onFailure { error ->
                    if (error is CancellationException && error !is TimeoutCancellationException) {
                        throw error
                    }
                    logger.error(error) { "Failed to load popular videos" }
                    _uiState.update { it.copy(popularError = true) }
                }

                _uiState.update { it.copy(popularLoading = false) }
            }
        }

        /**
         * 清空热门数据并重新加载。
         */
        fun refreshPopular() {
            popularNextPage = PopularVideoPage()
            _uiState.update {
                it.copy(popularItems = emptyList(), popularHasMore = true, popularError = false)
            }
            loadPopular()
        }

        /**
         * 加载更多动态视频。
         *
         * 需要登录，未登录时不执行。
         * 超过 [LOAD_TIMEOUT_MS] 未返回时标记为加载失败。
         */
        fun loadDynamic() {
            if (!_uiState.value.isLogin) return
            viewModelScope.launch {
                val current = _uiState.value
                if (current.dynamicLoading || !current.dynamicHasMore) return@launch

                _uiState.update { it.copy(dynamicLoading = true, dynamicError = false) }

                // 首屏（列表为空）连续补齐到 >= 20 条、最多 3 页，避免 TV 上只显示
                // 一页（约 10 条）就停住；已有数据时每次只追加一页。
                val isFirstLoad = current.dynamicItems.isEmpty()
                val maxLoadCount = if (isFirstLoad) 3 else 1
                var loadCount = 0
                var failed = false
                while (loadCount < maxLoadCount) {
                    val nextPage = dynamicCurrentPage + 1
                    val data =
                        try {
                            withTimeout(LOAD_TIMEOUT_MS) {
                                userRepository.getDynamicVideos(
                                    page = nextPage,
                                    offset = dynamicHistoryOffset.orEmpty(),
                                    updateBaseline = dynamicUpdateBaseline.orEmpty(),
                                    preferApiType = prefApiType(),
                                )
                            }
                        } catch (error: TimeoutCancellationException) {
                            logger.error(error) { "Load dynamic videos timeout" }
                            failed = true
                            break
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Throwable) {
                            logger.error(error) { "Failed to load dynamic videos" }
                            failed = true
                            break
                        }

                    if (data.videos.isEmpty()) {
                        _uiState.update { it.copy(dynamicHasMore = false) }
                        break
                    }
                    dynamicCurrentPage = nextPage
                    dynamicHistoryOffset = data.historyOffset
                    dynamicUpdateBaseline = data.updateBaseline
                    _uiState.update {
                        it.copy(
                            dynamicItems = it.dynamicItems + data.videos,
                            dynamicHasMore = data.hasMore,
                        )
                    }
                    loadCount++
                    if (!isFirstLoad || _uiState.value.dynamicItems.size >= 20 || !data.hasMore) break
                }

                _uiState.update { it.copy(dynamicLoading = false, dynamicError = failed) }
            }
        }

        /**
         * 清空动态数据并重新加载。
         */
        fun refreshDynamic() {
            dynamicCurrentPage = 0
            dynamicHistoryOffset = null
            dynamicUpdateBaseline = null
            _uiState.update {
                it.copy(dynamicItems = emptyList(), dynamicHasMore = true, dynamicError = false)
            }
            loadDynamic()
            loadFollowedUsers()
        }

        /**
         * 加载当前登录用户的完整关注列表。
         *
         * `getFollowedUsers` 内部已按 total 分页并发拉取全量（不是只取第一页），
         * 返回的 [FollowedUser] 带真实头像 URL。动态页左侧 UP 面板以此为准，
         * 而非从动态流去重（那样既不全，也拿不到没发过动态的 UP 和头像）。
         */
        fun loadFollowedUsers() {
            // 直接读账号仓库的当前 uid：冷启动时 currentUid 可能还没同步过来，
            // 依赖它会漏掉首次加载。账号仓库的 uiState 在 init 时已恢复 uid。
            val uid = accountRepository.uiState.value.uid
            if (!_uiState.value.isLogin || uid == 0L) return
            if (_uiState.value.followedLoading) return
            _uiState.update { it.copy(followedLoading = true, followedError = false) }
            viewModelScope.launch {
                runCatching {
                    withTimeout(FOLLOW_LOAD_TIMEOUT_MS) {
                        userRepository.getFollowedUsers(mid = uid, preferApiType = prefApiType())
                    }
                }.onSuccess { users ->
                    _uiState.update {
                        it.copy(followedUsers = users, followedLoading = false, followedError = false)
                    }
                }.onFailure { error ->
                    if (error is CancellationException && error !is TimeoutCancellationException) {
                        throw error
                    }
                    logger.error(error) { "Failed to load followed users" }
                    _uiState.update { it.copy(followedLoading = false, followedError = true) }
                }
            }
        }

        /**
         * 刷新指定 Tab 的数据。
         *
         * @param tab 目标 Tab。
         */
        fun refresh(tab: dev.frost819.newbv.data.datastore.HomeTopNavItem) {
            when (tab) {
                dev.frost819.newbv.data.datastore.HomeTopNavItem.Recommend -> refreshRecommend()
                dev.frost819.newbv.data.datastore.HomeTopNavItem.Popular -> refreshPopular()
                dev.frost819.newbv.data.datastore.HomeTopNavItem.Dynamics -> refreshDynamic()
            }
        }

        /**
         * 加载指定 Tab 的更多数据。
         *
         * @param tab 目标 Tab。
         */
        fun loadMore(tab: dev.frost819.newbv.data.datastore.HomeTopNavItem) {
            when (tab) {
                dev.frost819.newbv.data.datastore.HomeTopNavItem.Recommend -> loadRecommend()
                dev.frost819.newbv.data.datastore.HomeTopNavItem.Popular -> loadPopular()
                dev.frost819.newbv.data.datastore.HomeTopNavItem.Dynamics -> loadDynamic()
            }
        }

        /**
         * 更新登录状态（登录/登出时调用）。
         */
        fun updateLoginState(isLogin: Boolean) {
            _uiState.update { it.copy(isLogin = isLogin) }
            if (isLogin) {
                if (_uiState.value.dynamicItems.isEmpty()) loadDynamic()
                if (_uiState.value.followedUsers.isEmpty()) loadFollowedUsers()
            } else {
                dynamicCurrentPage = 0
                dynamicHistoryOffset = null
                dynamicUpdateBaseline = null
                _uiState.update {
                    it.copy(
                        dynamicItems = emptyList(),
                        dynamicHasMore = true,
                        dynamicError = false,
                        currentUid = 0L,
                        followedUsers = emptyList(),
                        followedError = false,
                    )
                }
            }
        }

        /**
         * 切换用户后刷新所有数据。
         *
         * 清空推荐/热门/动态列表并重新加载，确保展示新用户的个性化内容。
         *
         * @param uid 新用户 UID。
         */
        private fun onUserSwitched(uid: Long) {
            _uiState.update { it.copy(currentUid = uid) }
            refreshRecommend()
            refreshPopular()
            refreshDynamic()
        }
    }
