package dev.whitehornet.autoskip.core.data

/** Consulta el estado real del sistema Android (nunca se asume). */
interface SystemStatusProvider {
    fun isServiceEnabled(): Boolean
    fun isYouTubeInstalled(): Boolean
}
