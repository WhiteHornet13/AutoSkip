package dev.whitehornet.autoskip.feature.detection

import android.view.accessibility.AccessibilityNodeInfo

/** Libera un nodo de accesibilidad ignorando errores si ya estaba reciclado. */
fun AccessibilityNodeInfo.releaseCompat() {
    try {
        @Suppress("DEPRECATION")
        recycle()
    } catch (_: IllegalStateException) {
        // Ya reciclado: nada que hacer.
    }
}
