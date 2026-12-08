package dev.whitehornet.autoskip.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.whitehornet.autoskip.core.data.AutoSkipRepository
import dev.whitehornet.autoskip.core.data.AutoSkipState
import dev.whitehornet.autoskip.core.data.SystemStatusProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val repository: AutoSkipRepository,
    private val systemStatus: SystemStatusProvider,
) : ViewModel() {

    private data class SystemSnapshot(val serviceEnabled: Boolean, val youTubeInstalled: Boolean)

    private val system = MutableStateFlow(readSystem())

    val uiState: StateFlow<HomeUiState> =
        combine(repository.state, system) { app, sys -> toUiState(app, sys) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = toUiState(repository.state.value, system.value),
            )

    /** Vuelve a consultar al sistema (se llama al volver a la app desde los ajustes de Android). */
    fun refreshSystemStatus() {
        system.value = readSystem()
    }

    fun setEnabled(enabled: Boolean) = repository.setEnabled(enabled)

    private fun readSystem() = SystemSnapshot(
        serviceEnabled = systemStatus.isServiceEnabled(),
        youTubeInstalled = systemStatus.isYouTubeInstalled(),
    )

    private fun toUiState(app: AutoSkipState, sys: SystemSnapshot) = HomeUiState(
        isServiceEnabledInSystem = sys.serviceEnabled,
        isYouTubeInstalled = sys.youTubeInstalled,
        isUserEnabled = app.isEnabled,
        isYouTubeInForeground = app.isYouTubeForeground,
        sessionSkipped = app.sessionSkipped,
        totalSkipped = app.totalSkipped,
    )
}
