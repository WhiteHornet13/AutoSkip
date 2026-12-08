package dev.whitehornet.autoskip.feature.detection

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkipLabelMatcherTest {
    @Test fun matchesKnownLabels() {
        listOf("Saltar", "Saltar anuncio", "Saltar anuncios", "Skip ad", "Skip ads", "  skip AD  ", "Saltar anuncio.")
            .forEach { assertTrue(it, SkipLabelMatcher.matches(it)) }
    }

    @Test fun rejectsPartialOrUnrelatedLabels() {
        listOf("Saltar intro", "Saltar en 5", "Skip intro", "No saltar", "", "   ")
            .forEach { assertFalse(it, SkipLabelMatcher.matches(it)) }
        assertFalse(SkipLabelMatcher.matches(null))
    }
}
