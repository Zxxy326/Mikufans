package dev.frost819.newbv.app.viewmodel.live

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.frost819.newbv.app.ui.component.livecard.LiveRoomCardData
import dev.frost819.newbv.app.ui.component.livecard.formatOnlineCount
import dev.frost819.newbv.biliapi.http.entity.live.FollowLiveRoom
import dev.frost819.newbv.biliapi.http.entity.live.LiveAreaParent
import dev.frost819.newbv.biliapi.http.entity.live.LiveRoomItem
import dev.frost819.newbv.biliapi.repositories.LiveRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

/**
 * 直播主页 ViewModel。
 *
 * 管理三个区域的状态：我的关注、推荐分区、推荐信息流。
 */
@HiltViewModel
class LiveHomeViewModel
    @Inject
    constructor(
        private val liveRepository: LiveRepository,
    ) : ViewModel() {
        companion object {
            private const val LOAD_TIMEOUT_MS = 10_000L
        }

        private val _uiState = MutableStateFlow(LiveHomeUiState())
        val uiState: StateFlow<LiveHomeUiState> = _uiState.asStateFlow()

        /** 分区列表当前页码（从 1 开始），与选中的父分区绑定。 */
        private var areaCurrentPage = 1

        init {
            loadFollowLive()
            loadAreaList()
            loadRecommend()
        }

        /**
         * 加载关注主播正在直播的房间列表。
         */
        fun loadFollowLive() {
            _uiState.update {
                it.copy(
                    followItems = emptyList(),
                    followLoading = true,
                    followError = false,
                )
            }

            viewModelScope.launch {
                runCatching {
                    withTimeout(LOAD_TIMEOUT_MS) {
                        val result = liveRepository.getFollowLive()
                        result.rooms.filter { it.liveStatus == 1 }.map { it.toCardData() } to result.total
                    }
                }.onSuccess { (items, total) ->
                    _uiState.update {
                        it.copy(
                            followItems = items,
                            followTotal = total,
                            followLoading = false,
                            followError = false,
                        )
                    }
                }.onFailure { error ->
                    if (error is CancellationException && error !is TimeoutCancellationException) {
                        throw error
                    }
                    _uiState.update {
                        it.copy(
                            followLoading = false,
                            followError = true,
                        )
                    }
                }
            }
        }

        /**
         * 加载分区列表。
         */
        fun loadAreaList() {
            if (_uiState.value.areaLoading) return

            _uiState.update { it.copy(areaLoading = true, areaError = false) }

            viewModelScope.launch {
                runCatching {
                    withTimeout(LOAD_TIMEOUT_MS) {
                        liveRepository.getLiveAreaList()
                    }
                }.onSuccess { areas ->
                    _uiState.update {
                        it.copy(
                            areaList = areas,
                            areaLoading = false,
                            areaError = false,
                        )
                    }
                    // 用户可能在分区目录到达前就按了某个分区，补加载一次。
                    _uiState.value.pendingAreaTab?.let { tab ->
                        _uiState.update { it.copy(pendingAreaTab = null) }
                        areas.getOrNull(tab - 1)?.let { parent -> loadArea(parent.id) }
                    }
                }.onFailure { error ->
                    if (error is CancellationException && error !is TimeoutCancellationException) {
                        throw error
                    }
                    _uiState.update {
                        it.copy(
                            areaLoading = false,
                            areaError = true,
                        )
                    }
                }
            }
        }

        /**
         * 切换分区 tab。
         *
         * [tabIndex] = 0 表示"推荐"，>0 对应 [LiveHomeUiState.areaList] 的
         * `tabIndex - 1` 项（父分区）。切换后清空旧列表并加载对应数据，
         * 避免此前"点了分区只换高亮、内容不变"的问题。
         */
        fun selectTab(tabIndex: Int) {
            val current = _uiState.value
            if (current.selectedTabIndex == tabIndex &&
                (current.recommendItems.isNotEmpty() || current.areaItems.isNotEmpty())
            ) {
                return
            }
            _uiState.update {
                it.copy(
                    selectedTabIndex = tabIndex,
                    recommendItems = emptyList(),
                    areaItems = emptyList(),
                    recommendHasMore = true,
                    areaHasMore = true,
                    recommendError = false,
                    areaError = false,
                )
            }
            if (tabIndex == 0) {
                loadRecommend()
            } else {
                val parent = _uiState.value.areaList.getOrNull(tabIndex - 1)
                if (parent != null) {
                    loadArea(parent.id)
                } else {
                    // 分区目录还没到：等它加载完再补一次（见 loadAreaList）。
                    _uiState.update { it.copy(pendingAreaTab = tabIndex) }
                }
            }
        }

        /**
         * 加载指定父分区的直播间（第一页，连续补齐首屏）。
         */
        fun loadArea(parentAreaId: Int) {
            areaCurrentPage = 1
            _uiState.update {
                it.copy(areaItems = emptyList(), areaLoading = true, areaError = false, areaHasMore = true)
            }
            viewModelScope.launch {
                var failed = false
                // 首屏连续补齐到 >= 20 条、最多 3 页。
                for (attempt in 0 until 3) {
                    val result =
                        runCatching {
                            withTimeout(LOAD_TIMEOUT_MS) {
                                liveRepository.getAreaLiveList(
                                    parentAreaId = parentAreaId,
                                    areaId = 0,
                                    page = areaCurrentPage,
                                )
                            }
                        }.getOrElse { error ->
                            if (error is CancellationException && error !is TimeoutCancellationException) {
                                throw error
                            }
                            failed = true
                            null
                        }
                    if (result == null) {
                        failed = true
                        break
                    }
                    val items = result.list.map { it.toCardData() }
                    if (items.isEmpty()) {
                        _uiState.update { it.copy(areaHasMore = false) }
                        break
                    }
                    _uiState.update {
                        it.copy(
                            areaItems = it.areaItems + items,
                            areaHasMore = result.hasMore,
                        )
                    }
                    if (_uiState.value.areaItems.size >= 20 || !result.hasMore) break
                    areaCurrentPage++
                }
                _uiState.update { it.copy(areaLoading = false, areaError = failed) }
            }
        }

        /**
         * 加载更多当前分区直播间（触底分页）。
         */
        fun loadMoreArea() {
            if (_uiState.value.areaLoading || !_uiState.value.areaHasMore) return
            val parent = _uiState.value.areaList.getOrNull(_uiState.value.selectedTabIndex - 1) ?: return
            val nextPage = areaCurrentPage + 1
            _uiState.update { it.copy(areaLoading = true, areaError = false) }
            viewModelScope.launch {
                val result =
                    runCatching {
                        withTimeout(LOAD_TIMEOUT_MS) {
                            liveRepository.getAreaLiveList(
                                parentAreaId = parent.id,
                                areaId = 0,
                                page = nextPage,
                            )
                        }
                    }.getOrElse { error ->
                        if (error is CancellationException && error !is TimeoutCancellationException) {
                            throw error
                        }
                        null
                    }
                if (result == null) {
                    _uiState.update { it.copy(areaLoading = false, areaError = true) }
                    return@launch
                }
                val items = result.list.map { it.toCardData() }
                if (items.isNotEmpty()) areaCurrentPage = nextPage
                _uiState.update {
                    it.copy(
                        areaItems = it.areaItems + items,
                        areaHasMore = result.hasMore,
                        areaLoading = false,
                        areaError = false,
                    )
                }
            }
        }

        /**
         * 加载推荐直播间列表。
         */
        fun loadRecommend() {
            _uiState.update {
                it.copy(
                    recommendItems = emptyList(),
                    recommendLoading = true,
                    recommendError = false,
                    recommendHasMore = true,
                )
            }

            viewModelScope.launch {
                val accumulated = mutableListOf<LiveRoomCardData>()
                val seen = mutableSetOf<Long>()
                var failed = false
                // 推荐接口无分页、每次返回随机列表：首屏连续请求去重累积到 >= 20 条，
                // 最多 3 次；避免只显示一页（约 10 条）就被当成"加载不全"。
                for (attempt in 0 until 3) {
                    val batch =
                        runCatching {
                            withTimeout(LOAD_TIMEOUT_MS) {
                                liveRepository.getLiveRecommend().list.map { it.toCardData() }
                            }
                        }.getOrElse { error ->
                            if (error is CancellationException && error !is TimeoutCancellationException) {
                                throw error
                            }
                            failed = true
                            emptyList()
                        }
                    batch.forEach { room -> if (seen.add(room.roomId)) accumulated.add(room) }
                    if (accumulated.size >= 20 || failed) break
                }
                _uiState.update {
                    it.copy(
                        recommendItems = accumulated,
                        recommendHasMore = accumulated.isNotEmpty(),
                        recommendLoading = false,
                        recommendError = failed && accumulated.isEmpty(),
                    )
                }
            }
        }

        /**
         * 加载更多推荐直播间（下拉加载）。
         *
         * 推荐接口无分页参数，每次调用返回随机推荐列表。
         * 通过去重避免重复项；若连续 3 次返回全部为已存在项，则停止继续加载。
         */
        fun loadMoreRecommend() {
            if (_uiState.value.recommendLoading || !_uiState.value.recommendHasMore) return

            _uiState.update { it.copy(recommendLoading = true, recommendError = false) }

            viewModelScope.launch {
                runCatching {
                    withTimeout(LOAD_TIMEOUT_MS) {
                        val existingIds =
                            _uiState.value.recommendItems
                                .map { it.roomId }
                                .toSet()
                        val newItems = mutableListOf<LiveRoomCardData>()
                        val seenInBatch = mutableSetOf<Long>()
                        var attempts = 0
                        while (newItems.isEmpty() && attempts < 3) {
                            val response = liveRepository.getLiveRecommend()
                            response.list
                                .map { it.toCardData() }
                                .filter { it.roomId !in existingIds }
                                .filter { seenInBatch.add(it.roomId) }
                                .let { newItems.addAll(it) }
                            attempts++
                        }
                        newItems
                    }
                }.onSuccess { newItems ->
                    _uiState.update {
                        it.copy(
                            recommendItems = it.recommendItems + newItems,
                            recommendHasMore = newItems.isNotEmpty(),
                            recommendLoading = false,
                            recommendError = false,
                        )
                    }
                }.onFailure { error ->
                    if (error is CancellationException && error !is TimeoutCancellationException) {
                        throw error
                    }
                    _uiState.update {
                        it.copy(
                            recommendLoading = false,
                            recommendError = true,
                        )
                    }
                }
            }
        }
    }

private fun FollowLiveRoom.toCardData(): LiveRoomCardData {
    val coverUrl = coverFromUser.ifBlank { keyframe }
    return LiveRoomCardData(
        roomId = roomId,
        title = title,
        uname = uname.ifBlank { nickname },
        uid = uid,
        cover = coverUrl,
        face = face,
        areaV2Name = areaV2Name,
        areaV2ParentName = areaV2ParentName,
        onlineString = formatOnlineCount(online),
        watchedString = "",
    )
}

private fun LiveRoomItem.toCardData(): LiveRoomCardData {
    val coverUrl = cover.ifBlank { keyframe.ifBlank { userCover } }
    return LiveRoomCardData(
        roomId = roomId.toLong(),
        title = title,
        uname = uname,
        uid = uid,
        cover = coverUrl,
        face = face,
        areaV2Name = areaV2Name,
        areaV2ParentName = areaV2ParentName,
        onlineString = formatOnlineCount(online),
        watchedString = watchedShow?.textSmall ?: "",
    )
}

data class LiveHomeUiState(
    val followItems: List<LiveRoomCardData> = emptyList(),
    val followLoading: Boolean = false,
    val followError: Boolean = false,
    /** 正在直播的关注人数（服务端返回，0 表示未知）。 */
    val followTotal: Int = 0,
    val areaList: List<LiveAreaParent> = emptyList(),
    val areaLoading: Boolean = false,
    val areaError: Boolean = false,
    /** 当前选中的 tab：0 = 推荐，>0 对应 areaList[tab-1] 的父分区。 */
    val selectedTabIndex: Int = 0,
    /** 目录未就绪时暂存的待加载分区 tab。 */
    val pendingAreaTab: Int? = null,
    val recommendItems: List<LiveRoomCardData> = emptyList(),
    val recommendLoading: Boolean = false,
    val recommendError: Boolean = false,
    val recommendHasMore: Boolean = true,
    /** 当前分区的直播间列表（推荐 tab 下为空）。 */
    val areaItems: List<LiveRoomCardData> = emptyList(),
    val areaHasMore: Boolean = true,
)
