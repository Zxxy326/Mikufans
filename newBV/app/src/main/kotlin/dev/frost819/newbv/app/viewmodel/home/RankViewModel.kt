package dev.frost819.newbv.app.viewmodel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.frost819.newbv.biliapi.entity.rank.RankEntry
import dev.frost819.newbv.biliapi.entity.rank.RankTab
import dev.frost819.newbv.biliapi.repositories.RankRepository
import dev.frost819.newbv.core.log.Loggers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 排行榜页状态。 */
data class RankUiState(
    val tabs: List<RankTab> = RankTab.entries,
    val selectedIndex: Int = 0,
    val entries: List<RankEntry> = emptyList(),
    val loading: Boolean = false,
    val errorMessage: String? = null,
)

/**
 * 排行榜 ViewModel。
 *
 * 切换分区时取消上一次请求：电视上快速左右切 tab 很常见，
 * 旧请求若晚于新请求返回会把列表覆盖成错误分区的数据。
 */
@HiltViewModel
class RankViewModel @Inject constructor(
    private val rankRepository: RankRepository,
) : ViewModel() {

    private val logger = Loggers.get("RankViewModel")

    private val _uiState = MutableStateFlow(RankUiState())
    val uiState: StateFlow<RankUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        selectTab(0)
    }

    fun selectTab(index: Int) {
        val tabs = _uiState.value.tabs
        if (index !in tabs.indices) return
        _uiState.update {
            it.copy(
                selectedIndex = index,
                entries = emptyList(),
                loading = true,
                errorMessage = null,
            )
        }
        load(tabs[index])
    }

    fun retry() {
        val state = _uiState.value
        load(state.tabs[state.selectedIndex])
    }

    private fun load(tab: RankTab) {
        loadJob?.cancel()
        loadJob =
            viewModelScope.launch {
                runCatching { rankRepository.getRankEntries(tab) }
                    .onSuccess { entries ->
                        _uiState.update {
                            // 只接受当前 tab 的结果，避免并发时的陈旧回调
                            if (it.tabs[it.selectedIndex] != tab) {
                                it
                            } else {
                                it.copy(entries = entries, loading = false, errorMessage = null)
                            }
                        }
                    }
                    .onFailure { error ->
                        logger.error(error) { "Failed to load rank tab ${tab.label}" }
                        _uiState.update {
                            if (it.tabs[it.selectedIndex] != tab) {
                                it
                            } else {
                                it.copy(
                                    loading = false,
                                    errorMessage = error.message ?: "榜单加载失败",
                                )
                            }
                        }
                    }
            }
    }
}
