package dev.whitehornet.autoskip.core.data

/** Estado compartido entre el servicio de accesibilidad y la interfaz. */
data class AutoSkipState(
    /** Interruptor del usuario dentro de la app. */
    val isEnabled: Boolean = true,
    /** `true` solo mientras el servicio confirma que YouTube está en primer plano. */
    val isYouTubeForeground: Boolean = false,
    /** Anuncios saltados desde que el servicio se conectó. */
    val sessionSkipped: Int = 0,
    /** Anuncios saltados en total (persistido localmente). */
    val totalSkipped: Long = 0L,
)
