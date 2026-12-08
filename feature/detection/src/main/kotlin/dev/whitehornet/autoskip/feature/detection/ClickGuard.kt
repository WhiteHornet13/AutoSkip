package dev.whitehornet.autoskip.feature.detection

/** Protección contra pulsaciones duplicadas: solo permite una pulsación por ventana de tiempo. */
class ClickGuard(
    private val windowMs: Long,
    private val clock: () -> Long,
) {
    private var lastClickAt: Long? = null

    fun tryAcquire(): Boolean {
        val now = clock()
        val last = lastClickAt
        if (last != null && now - last < windowMs) return false
        lastClickAt = now
        return true
    }

    fun reset() {
        lastClickAt = null
    }
}
