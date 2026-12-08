package dev.whitehornet.autoskip.core.common

/**
 * Configuración general de AutoSkip. Única fuente de constantes del proyecto.
 */
object AppConfig {

    /** Única aplicación sobre la que AutoSkip puede actuar. */
    const val YOUTUBE_PACKAGE = "com.google.android.youtube"

    /**
     * ID interno del botón «Saltar anuncio». Tiene prioridad absoluta sobre cualquier otro método.
     *
     * PENDIENTE DE VALIDACIÓN en un dispositivo real (Fase 3): YouTube puede cambiarlo entre versiones.
     */
    const val SKIP_BUTTON_VIEW_ID = "$YOUTUBE_PACKAGE:id/skip_ad_button"

    /** Textos de referencia para el método secundario (coincidencia exacta, sin distinguir mayúsculas). */
    val SKIP_LABELS: List<String> = listOf(
        "Saltar",
        "Saltar anuncio",
        "Saltar anuncios",
        "Skip ad",
        "Skip ads",
    )

    /** Ventana anti-duplicados tras una pulsación. */
    const val CLICK_DEBOUNCE_MS = 1_500L

    /** Intervalo mínimo entre dos exploraciones del árbol de accesibilidad provocadas por eventos. */
    const val SCAN_MIN_INTERVAL_MS = 200L

    /**
     * Mecanismo de recuperación limitado: mientras YouTube está en primer plano se programa UNA
     * comprobación cada [WATCHDOG_INTERVAL_MS]. Sirve para (a) detectar que el usuario salió de
     * YouTube y (b) reintentar si YouTube no emitió un evento. Se cancela al salir de YouTube.
     */
    const val WATCHDOG_INTERVAL_MS = 4_000L
    const val WATCHDOG_MAX_MISSES = 2

    /** Niveles máximos de ascenso buscando un contenedor pulsable. */
    const val MAX_PARENT_DEPTH = 4

    const val NOTIFICATION_CHANNEL_ID = "autoskip_service"
    const val NOTIFICATION_ID = 1001
}
