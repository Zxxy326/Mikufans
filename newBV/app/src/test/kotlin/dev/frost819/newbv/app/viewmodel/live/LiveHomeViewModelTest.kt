package dev.frost819.newbv.app.viewmodel.live

import com.google.common.truth.Truth.assertThat
import dev.frost819.newbv.biliapi.http.entity.live.AreaLiveListResult
import dev.frost819.newbv.biliapi.http.entity.live.FollowLiveResult
import dev.frost819.newbv.biliapi.http.entity.live.LiveAreaChild
import dev.frost819.newbv.biliapi.http.entity.live.LiveAreaParent
import dev.frost819.newbv.biliapi.http.entity.live.LiveRecommendResponse
import dev.frost819.newbv.biliapi.http.entity.live.LiveRoomItem
import dev.frost819.newbv.biliapi.repositories.LiveRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * [LiveHomeViewModel] 的单元测试。
 *
 * 验证：分区切换会真正换数据源、分区首屏补齐与触底分页、推荐首屏去重补齐。
 */
class LiveHomeViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repo: LiveRepository

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repo = mockk()
        coEvery { repo.getFollowLive(any()) } returns FollowLiveResult(emptyList(), false, 0)
        coEvery { repo.getLiveAreaList() } returns
            listOf(
                LiveAreaParent(id = 1, name = "网游", list = listOf(LiveAreaChild(name = "LOL"))),
                LiveAreaParent(id = 2, name = "手游", list = emptyList()),
            )
        coEvery { repo.getLiveRecommend() } returns LiveRecommendResponse(list = emptyList())
        coEvery { repo.getAreaLiveList(any(), any(), any(), any()) } returns
            AreaLiveListResult(emptyList(), false)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun room(id: Int) =
        LiveRoomItem(
            roomId = id,
            uid = 100L + id,
            title = "room $id",
            uname = "up $id",
            online = 100,
        )

    private fun createViewModel() = LiveHomeViewModel(repo)

    @Test
    fun `selectTab switches data source to real area list`() =
        runTest(testDispatcher) {
            val vm = createViewModel()
            advanceUntilIdle()

            coEvery { repo.getAreaLiveList(any(), any(), any(), any()) } answers {
                val page = thirdArg<Int>()
                AreaLiveListResult(listOf(room(page * 10)), hasMore = false)
            }

            // tab 1 = areaList[0] = 网游（父分区 id=1）
            vm.selectTab(1)
            advanceUntilIdle()

            assertThat(vm.uiState.value.selectedTabIndex).isEqualTo(1)
            assertThat(vm.uiState.value.areaItems).hasSize(1)
            assertThat(vm.uiState.value.areaItems[0].roomId).isEqualTo(10L)
            assertThat(vm.uiState.value.recommendItems).isEmpty()
            coVerify { repo.getAreaLiveList(parentAreaId = 1, areaId = 0, page = 1, sortType = "online") }
        }

    @Test
    fun `area first load fills up to 20 items across pages`() =
        runTest(testDispatcher) {
            val vm = createViewModel()
            advanceUntilIdle()

            coEvery { repo.getAreaLiveList(any(), any(), any(), any()) } answers {
                val page = thirdArg<Int>()
                AreaLiveListResult(listOf(room(page * 10)), hasMore = true)
            }

            vm.selectTab(1)
            advanceUntilIdle()

            // 每页 1 条且 hasMore=true → 首屏补齐 3 页后停止。
            assertThat(vm.uiState.value.areaItems).hasSize(3)
        }

    @Test
    fun `loadMoreArea appends next page`() =
        runTest(testDispatcher) {
            val vm = createViewModel()
            advanceUntilIdle()

            coEvery { repo.getAreaLiveList(any(), any(), any(), any()) } answers {
                val page = thirdArg<Int>()
                AreaLiveListResult(listOf(room(page * 10)), hasMore = true)
            }
            vm.selectTab(1)
            advanceUntilIdle()
            val before = vm.uiState.value.areaItems.size

            vm.loadMoreArea()
            advanceUntilIdle()

            assertThat(vm.uiState.value.areaItems).hasSize(before + 1)
            coVerify { repo.getAreaLiveList(parentAreaId = 1, areaId = 0, page = 2, sortType = "online") }
        }

    @Test
    fun `recommend first load dedupes across batches`() =
        runTest(testDispatcher) {
            val vm = createViewModel()
            advanceUntilIdle()

            var call = 0
            coEvery { repo.getLiveRecommend() } answers {
                call++
                LiveRecommendResponse(list = listOf(room(call), room(call)), hasMore = 1)
            }
            vm.loadRecommend()
            advanceUntilIdle()

            // 三批各有重复项，去重后应为 3 条。
            assertThat(vm.uiState.value.recommendItems).hasSize(3)
        }
}
