package app.atrium.feature.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoStallWatchdogTest {

    @Test
    fun advancingPlaybackNeverStalls() {
        val watchdog = VideoStallWatchdog(timeoutMs = 45_000L)
        watchdog.reset(0L)

        assertFalse(watchdog.onSample(0L, 5_000L))
        assertFalse(watchdog.onSample(5_000L, 10_000L))
        assertFalse(watchdog.onSample(10_000L, 15_000L))
        assertFalse(watchdog.onSample(20_000L, 60_000L))
    }

    @Test
    fun frozenPositionSkipsAfterTimeout() {
        val watchdog = VideoStallWatchdog(timeoutMs = 45_000L)
        watchdog.reset(0L)

        assertFalse(watchdog.onSample(1_000L, 5_000L))
        assertFalse(watchdog.onSample(1_000L, 49_000L))
        assertTrue(watchdog.onSample(1_000L, 50_000L))
    }

    @Test
    fun resetStartsAFreshWindow() {
        val watchdog = VideoStallWatchdog(timeoutMs = 10_000L)
        watchdog.reset(0L)
        assertFalse(watchdog.onSample(0L, 5_000L))
        watchdog.reset(30_000L)
        assertFalse(watchdog.onSample(0L, 30_000L))
        assertFalse(watchdog.onSample(0L, 35_000L))
        assertTrue(watchdog.onSample(0L, 40_000L))
    }
}
