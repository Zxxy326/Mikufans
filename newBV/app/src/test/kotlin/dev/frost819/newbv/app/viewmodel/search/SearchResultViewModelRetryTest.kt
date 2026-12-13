package dev.frost819.newbv.app.viewmodel.search

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import dev.frost819.newbv.biliapi.entity.ApiType
import dev.frost819.newbv.biliapi.repositories.SearchFilterDuration
import dev.frost819.newbv.biliapi.repositories.SearchFilterOrderType
import dev.frost819.newbv.biliapi.repositories.SearchRepository
import dev.frost819.newbv.biliapi.repositories.SearchType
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
import java.io.IOException
import dev.frost819.newbv.data.datastore.ApiType as DataApiType

/**
 * [SearchResultViewModel] 的自动重试测试。
 *
 * 动机：B 站搜索接口偶发失败（风控 412 / 瞬时超时），实测"原地再点一次就好"。
 * 这里用假仓库确定性地制造失败，验证：
 * 1. 失败后会重试并成功，UI 不进入错误态；
 * 2. 连续失败达到上限后进入错误态（保留手动重试入口）。
 */
class SearchResultViewModelRetryTest {
    private val testDispatcher = StandardTestDispatcher()

    private lateinit var searchRepository: SearchRepository

    private val emptyResult =
        SearchTypeResult(
            page = dev.frost819.newbv.biliapi.repositories.SearchTypePage(),
            hasMore = false,
        )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        searchRepository = mockk()
        mockkObject(Prefs)
        every { Prefs.apiType } returns DataApiType.Web
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(Prefs)
        Dispatchers.resetMain()
    }

    private fun createViewModel(): SearchResultViewModel =
        SearchResultViewModel(
            searchRepository = searchRepository,
            savedStateHandle = SavedStateHandle(mapOf("keyword" to "BV1v1Cnz5Ejt")),
        )

    @Test
    fun `retries after a transient failure and ends without error`() =
        runTest(testDispatcher) {
            var calls = 0
            coEvery { searchRepository.searchType(any(), any(), any(), any(), any(), any(), any()) } answers {
                calls++
                // 每个类型第一次都失败，第二次成功：模拟风控/瞬时超时后重试即可
                if (calls % 2 == 1) throw IOException("precondition failed")
                emptyResult
            }

            val viewModel = createViewModel()
            advanceUntilIdle()

            val video = viewModel.uiState.value.results[SearchType.Video]
            assertThat(video).isNotNull()
            assertThat(video!!.error).isFalse()
            assertThat(video.isLoading).isFalse()
            // 关键行为：每个类型第一次必失败，最终仍应成功 —— 说明确实发生过重试。
            // 不断言精确调用次数：5 个类型并发，重试自身也可能命中"失败位"，次数不稳定。
            assertThat(calls).isGreaterThan(SearchType.entries.size)
        }

    @Test
    fun `gives up after max retries and surfaces error`() =
        runTest(testDispatcher) {
            var calls = 0
            coEvery { searchRepository.searchType(any(), any(), any(), any(), any(), any(), any()) } answers {
                calls++
                throw IOException("always fails")
            }

            val viewModel = createViewModel()
            advanceUntilIdle()

            val video = viewModel.uiState.value.results[SearchType.Video]
            assertThat(video!!.error).isTrue()
            assertThat(video.isLoading).isFalse()
            // 1 次首试 + 2 次重试 = 3 次/类型
            assertThat(calls).isEqualTo(SearchType.entries.size * 3)
        }
}
