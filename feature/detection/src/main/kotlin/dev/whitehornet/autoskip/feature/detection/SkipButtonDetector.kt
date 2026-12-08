package dev.whitehornet.autoskip.feature.detection

import android.view.accessibility.AccessibilityNodeInfo
import dev.whitehornet.autoskip.core.common.AppConfig

/**
 * Identifica el botón «Saltar anuncio» de YouTube.
 *
 * Orden de prioridad:
 * 1. ID interno ([AppConfig.SKIP_BUTTON_VIEW_ID]) — prioridad absoluta.
 * 2. Texto / contentDescription con coincidencia exacta ([SkipLabelMatcher]).
 *
 * Usa las búsquedas nativas del framework (no recorre el árbol a mano) y nunca usa coordenadas.
 */
class SkipButtonDetector {

    /**
     * Devuelve el nodo que debe pulsarse (el botón o un ancestro pulsable), o `null`.
     * El llamador es responsable de liberarlo con [releaseCompat]. El nodo [root] NO se libera aquí.
     */
    fun findClickTarget(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (!YouTubePackageFilter.isYouTube(root.packageName)) return null
        return findByViewId(root) ?: findByLabel(root)
    }

    private fun findByViewId(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val candidates = root.findAccessibilityNodeInfosByViewId(AppConfig.SKIP_BUTTON_VIEW_ID)
            ?: return null
        return selectTarget(candidates, requireLabel = false)
    }

    private fun findByLabel(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val candidates = mutableListOf<AccessibilityNodeInfo>()
        for (label in AppConfig.SKIP_LABELS) {
            root.findAccessibilityNodeInfosByText(label)?.let(candidates::addAll)
        }
        return selectTarget(candidates, requireLabel = true)
    }

    private fun selectTarget(
        candidates: List<AccessibilityNodeInfo>,
        requireLabel: Boolean,
    ): AccessibilityNodeInfo? {
        var target: AccessibilityNodeInfo? = null
        for (candidate in candidates) {
            if (target == null && isEligible(candidate, requireLabel)) {
                target = resolveClickTarget(candidate)
            }
        }
        for (candidate in candidates) {
            if (candidate !== target) candidate.releaseCompat()
        }
        return target
    }

    private fun isEligible(node: AccessibilityNodeInfo, requireLabel: Boolean): Boolean {
        if (!YouTubePackageFilter.isYouTube(node.packageName)) return false
        if (!node.isVisibleToUser || !node.isEnabled) return false
        if (requireLabel &&
            !SkipLabelMatcher.matches(node.text) &&
            !SkipLabelMatcher.matches(node.contentDescription)
        ) {
            return false
        }
        return true
    }

    /** El propio nodo si es pulsable; si no, el primer ancestro pulsable y habilitado. */
    private fun resolveClickTarget(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isClickable) return node
        var current = node.parent
        var depth = 0
        while (current != null && depth < AppConfig.MAX_PARENT_DEPTH) {
            if (current.isClickable) {
                if (current.isEnabled && YouTubePackageFilter.isYouTube(current.packageName)) {
                    return current
                }
                current.releaseCompat()
                return null
            }
            val next = current.parent
            current.releaseCompat()
            current = next
            depth++
        }
        current?.releaseCompat()
        return null
    }
}
