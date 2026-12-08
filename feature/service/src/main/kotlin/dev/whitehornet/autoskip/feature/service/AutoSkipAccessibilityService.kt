package dev.whitehornet.autoskip.feature.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import dev.whitehornet.autoskip.core.common.AppConfig
import dev.whitehornet.autoskip.core.data.AutoSkipRepository
import dev.whitehornet.autoskip.feature.detection.ClickGuard
import dev.whitehornet.autoskip.feature.detection.SkipButtonDetector
import dev.whitehornet.autoskip.feature.detection.YouTubePackageFilter
import dev.whitehornet.autoskip.feature.detection.releaseCompat

/**
 * Servicio de accesibilidad de AutoSkip.
 *
 * Arquitectura basada en eventos: el sistema solo entrega eventos de YouTube (filtro de paquete en
 * `accessibility_service_config.xml`). Cada evento dispara, como mucho, una exploración puntual
 * mediante búsquedas nativas del framework. No hay bucles de escaneo.
 *
 * Única excepción acotada ("recuperación limitada"): mientras YouTube está en primer plano se
 * programa un único [watchdog] cada [AppConfig.WATCHDOG_INTERVAL_MS]. Android no avisa cuando el
 * usuario sale de una app filtrada, así que este tick comprueba que YouTube sigue activo (y
 * reintenta la detección). Se cancela al salir de YouTube o desactivar AutoSkip.
 */
class AutoSkipAccessibilityService : AccessibilityService() {

    private val repository by lazy { AutoSkipRepository.getInstance(applicationContext) }
    private val notification by lazy { AutoSkipNotification(applicationContext) }
    private val detector = SkipButtonDetector()
    private val clickGuard = ClickGuard(AppConfig.CLICK_DEBOUNCE_MS, SystemClock::elapsedRealtime)
    private val handler = Handler(Looper.getMainLooper())
    private val watchdog = Runnable { onWatchdogTick() }

    private var sessionActive = false
    private var lastScanAt = 0L
    private var watchdogMisses = 0

    override fun onServiceConnected() {
        super.onServiceConnected()
        repository.startNewSession()
        notification.ensureChannel()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Comprobación obligatoria del paquete de origen antes de cualquier acción.
        if (event == null || !YouTubePackageFilter.isYouTube(event.packageName)) return

        if (!repository.state.value.isEnabled) {
            endSession()
            return
        }
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) {
            return
        }
        if (sessionActive &&
            SystemClock.elapsedRealtime() - lastScanAt < AppConfig.SCAN_MIN_INTERVAL_MS
        ) {
            return
        }
        safely { processActiveWindow() }
    }

    override fun onInterrupt() {
        endSession()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        endSession()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        endSession()
        super.onDestroy()
    }

    /**
     * Examina la ventana activa. Devuelve `true` si pertenece a YouTube.
     * Inicia la sesión la primera vez que confirma que YouTube está en primer plano.
     */
    private fun processActiveWindow(): Boolean {
        val root = rootInActiveWindow ?: return false
        try {
            if (!YouTubePackageFilter.isYouTube(root.packageName)) return false
            if (!sessionActive) beginSession()
            lastScanAt = SystemClock.elapsedRealtime()
            trySkip(root)
            return true
        } finally {
            root.releaseCompat()
        }
    }

    private fun trySkip(root: AccessibilityNodeInfo) {
        val target = detector.findClickTarget(root) ?: return
        try {
            if (!clickGuard.tryAcquire()) return
            if (target.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                repository.recordSkip()
                notification.show(repository.state.value.sessionSkipped)
            } else {
                clickGuard.reset()
            }
        } finally {
            target.releaseCompat()
        }
    }

    private fun beginSession() {
        sessionActive = true
        watchdogMisses = 0
        repository.setYouTubeForeground(true)
        notification.show(repository.state.value.sessionSkipped)
        scheduleWatchdog()
    }

    private fun endSession() {
        handler.removeCallbacks(watchdog)
        if (!sessionActive) return
        sessionActive = false
        watchdogMisses = 0
        clickGuard.reset()
        repository.setYouTubeForeground(false)
        notification.cancel()
    }

    private fun scheduleWatchdog() {
        handler.removeCallbacks(watchdog)
        handler.postDelayed(watchdog, AppConfig.WATCHDOG_INTERVAL_MS)
    }

    private fun onWatchdogTick() {
        if (!sessionActive) return
        if (!repository.state.value.isEnabled) {
            endSession()
            return
        }
        val inYouTube = safely { processActiveWindow() } ?: false
        watchdogMisses = if (inYouTube) 0 else watchdogMisses + 1
        if (watchdogMisses >= AppConfig.WATCHDOG_MAX_MISSES) {
            endSession()
        } else {
            scheduleWatchdog()
        }
    }

    private inline fun <T> safely(block: () -> T): T? = try {
        block()
    } catch (e: RuntimeException) {
        Log.w(TAG, "Error procesando la ventana de YouTube", e)
        null
    }

    private companion object {
        const val TAG = "AutoSkipService"
    }
}
