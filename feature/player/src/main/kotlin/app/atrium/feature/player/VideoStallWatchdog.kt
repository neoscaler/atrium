package app.atrium.feature.player

internal const val VIDEO_STALL_TIMEOUT_MS = 45_000L
internal const val VIDEO_WATCHDOG_POLL_MS = 5_000L

/**
 * Skips a video that never advances (stalled network, broken stream) so a 24/7
 * player cannot hang on one slide. Progressing playback keeps resetting the timer.
 */
internal class VideoStallWatchdog(
    private val timeoutMs: Long = VIDEO_STALL_TIMEOUT_MS,
) {
    private var lastPosition: Long? = null
    private var lastProgressAt: Long = 0L

    fun reset(nowMs: Long) {
        lastPosition = null
        lastProgressAt = nowMs
    }

    fun onSample(positionMs: Long, nowMs: Long): Boolean {
        if (lastPosition == null || positionMs != lastPosition) {
            lastPosition = positionMs
            lastProgressAt = nowMs
            return false
        }
        return nowMs - lastProgressAt >= timeoutMs
    }
}
