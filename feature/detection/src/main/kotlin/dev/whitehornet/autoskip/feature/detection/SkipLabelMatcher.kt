package dev.whitehornet.autoskip.feature.detection

import dev.whitehornet.autoskip.core.common.AppConfig
import java.util.Locale

/**
 * Coincidencia EXACTA (normalizada) con los textos de referencia.
 * No basta con que un texto contenga «Saltar»: «Saltar intro» no coincide.
 */
object SkipLabelMatcher {

    private val whitespace = Regex("\\s+")
    private val knownLabels: Set<String> = AppConfig.SKIP_LABELS.map(::normalize).toSet()

    fun matches(text: CharSequence?): Boolean {
        if (text.isNullOrBlank()) return false
        return normalize(text.toString()) in knownLabels
    }

    internal fun normalize(raw: String): String =
        raw.trim().trimEnd('.', '…').lowercase(Locale.ROOT).replace(whitespace, " ")
}
