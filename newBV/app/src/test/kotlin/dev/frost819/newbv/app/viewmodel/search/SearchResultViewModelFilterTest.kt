package dev.frost819.newbv.app.viewmodel.search

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import dev.frost819.newbv.app.data.filter.ContentFilter
import dev.frost819.newbv.app.ui.state.search.SearchResultItem
import dev.frost819.newbv.biliapi.repositories.SearchFilterDuration
import dev.frost819.newbv.biliapi.repositories.SearchFilterOrderType
import dev.frost819.newbv.biliapi.repositories.SearchRepository
import dev.frost819.newbv.biliapi.repositories.SearchType
import dev.frost819.newbv.biliapi.repositories.SearchTypePage
import dev.frost819.newbv.biliapi.repositories.SearchTypeResult
import dev.frost819.newbv.data.datastore.Prefs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import dev.frost819.newbv.data.datastore.ApiType as DataApiType

/**
 * 搜索结果接入本地内容过滤（关键词 / 正则 / 屏蔽 UP）的测试。
 *
 * 验证两点：
 * 1. 命中规则的视频、直播会被过滤掉，未命中的保留；
 * 2. 整页都被过滤时自动补翻下一页，避免用户只看到空列表。
 */
class SearchResultViewModelFilterTest {
    private val testDispatcher = StandardTestDispatcher()

    private lateinit var searchRepository: SearchRepository

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        searchRepository = mockk()
        mockkObject(Prefs)
        every { Prefs.apiType } returns DataApiType.Web
        mockkObject(ContentFilter)
        every { ContentFilter.blockTitle(any(), any()) } answers {
            firstArg<String>().contains("广告") || secondArg<Long>() == 999L
        }
        every { ContentFilter.blockUp(any()) } answers { firstArg<Long>() == 999L }
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(ContentFilter)
        unmockkObject(Prefs)
        Dispatchers.resetMain()
    }

    private fun video(aid: Long, title: String, mid: Long = aid) =
        SearchTypeResult.Video(
            aid = aid,
            bvid = "BV$aid",
            title = title,
            cover = "",
            author = "up",
            mid = mid,
            duration = 60,
            play = 1,
            danmaku = 1,
        )

    private fun createViewModel(): SearchResultViewModel =
        SearchResultViewModel(
            searchRepository = searchRepository,
            savedStateHandle = SavedStateHandle(mapOf("keyword" to "测试")),
        )

    @Test
    fun `filters blocked videos from search results`() =
        runTest(testDispatcher) {
            coEvery { searchRepository.searchType(any(), any(), any(), any(), any(), any(), any()) } answers {
                val type = secondArg<SearchType>()
                if (type == SearchType.Video) {
                    SearchTypeResult(
                        videos =
                            listOf(
                                video(1, "正常视频"),
                                video(2, "这是一条广告视频"),
                                video(3, "另一个正常视频", mid = 999L),
                            ),
                        page = SearchTypePage(nextPageForWeb = 2),
                        hasMore = false,
                    )
                } else {
                    SearchTypeResult(page = SearchTypePage(), hasMore = false)
                }
            }

            val viewModel = createViewModel()
            advanceUntilIdle()

            val items = viewModel.uiState.value.results[SearchType.Video]!!.items
            assertThat(items).hasSize(1)
            val kept = items.single() as SearchResultItem.VideoItem
            assertThat(kept.video.aid).isEqualTo(1L)
        }

    @Test
    fun `auto loads next page when whole page is filtered`() =
        runTest(testDispatcher) {
            coEvery { searchRepository.searchType(any(), any(), any(), any(), any(), any(), any()) } answers {
                val type = secondArg<SearchType>()
                val page = arg<SearchTypePage>(5)
                if (type != SearchType.Video) {
                    return@answers SearchTypeResult(page = SearchTypePage(), hasMore = false)
                }
                if (page.nextPageForWeb == 1) {
                    SearchTypeResult(
                        videos = listOf(video(10, "整页都是广告")),
                        page = SearchTypePage(nextPageForWeb = 2),
                        hasMore = true,
                    )
                } else {
                    SearchTypeResult(
                        videos = listOf(video(20, "第二页正常视频")),
                        page = SearchTypePage(nextPageForWeb = 3),
                        hasMore = false,
                    )
                }
            }

            val viewModel = createViewModel()
            advanceUntilIdle()

            val result = viewModel.uiState.value.results[SearchType.Video]!!
            assertThat(result.items).hasSize(1)
            val kept = result.items.single() as SearchResultItem.VideoItem
            assertThat(kept.video.aid).isEqualTo(20L)
            assertThat(result.error).isFalse()
        }
}
