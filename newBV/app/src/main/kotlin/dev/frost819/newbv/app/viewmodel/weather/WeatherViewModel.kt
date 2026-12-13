package dev.frost819.newbv.app.viewmodel.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.frost819.newbv.app.data.weather.WeatherRepository
import dev.frost819.newbv.app.data.weather.WeatherState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 顶部栏天气：仓库是单例，ViewModel 只在进入主页时触发一次「过期则刷新」。 */
@HiltViewModel
class WeatherViewModel
    @Inject
    constructor(
        private val repository: WeatherRepository,
    ) : ViewModel() {
        val uiState: StateFlow<WeatherState> =
            repository.state.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = WeatherState(),
            )

        init {
            viewModelScope.launch { repository.refreshIfStale() }
        }
    }
