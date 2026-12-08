package dev.whitehornet.autoskip.feature.detection

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClickGuardTest {
    private var now = 0L
    private val guard = ClickGuard(windowMs = 1_000L, clock = { now })

    @Test fun blocksDuplicatesInsideWindow() {
        assertTrue(guard.tryAcquire())
        now = 999
        assertFalse(guard.tryAcquire())
        now = 1_000
        assertTrue(guard.tryAcquire())
    }

    @Test fun resetAllowsImmediateClick() {
        assertTrue(guard.tryAcquire())
        guard.reset()
        assertTrue(guard.tryAcquire())
    }
}
