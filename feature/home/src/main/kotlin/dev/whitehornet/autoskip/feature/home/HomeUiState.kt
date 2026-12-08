package dev.whitehornet.autoskip.feature.home

/** Estado visible del servicio, derivado siempre de datos reales. */
enum class ServiceStatus { PermissionMissing, Paused, Ready }

data class HomeUiState(
    val isServiceEnabledInSystem: Boolean = false,
    val isYouTubeInstalled: Boolean = false,
    val isUserEnabled: Boolean = true,
    val isYouTubeInForeground: Boolean = false,
    val sessionSkipped: Int = 0,
    val totalSkipped: Long = 0L,
) {
    val status: ServiceStatus
        get() = when {
            !isServiceEnabledInSystem -> ServiceStatus.PermissionMissing
            !isUserEnabled -> ServiceStatus.Paused
            else -> ServiceStatus.Ready
        }

    /** El interruptor solo está encendido si el servicio realmente puede trabajar. */
    val isSwitchChecked: Boolean get() = status == ServiceStatus.Ready
}
