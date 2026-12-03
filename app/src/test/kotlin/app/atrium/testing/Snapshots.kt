package app.atrium.testing

import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage

private const val POLL_INTERVAL_MS = 300L
private const val SAMPLE_STEP = 16

/**
 * Captures once the frame stops changing. Coil decodes asynchronously, so a
 * single capture can race the image load and produce a flaky golden.
 */
fun ComposeContentTestRule.snapStable(path: String, attempts: Int = 15) {
    var previous: IntArray? = null
    repeat(attempts) {
        waitForIdle()
        mainClock.advanceTimeByFrame()
        waitForIdle()
        val bitmap = onRoot().captureToImage().asAndroidBitmap()
        val sample = bitmap.sampledPixels()
        val stable = previous?.contentEquals(sample) == true
        previous = sample
        if (stable) {
            bitmap.captureRoboImage(path)
            bitmap.recycle()
            return
        }
        bitmap.recycle()
        Thread.sleep(POLL_INTERVAL_MS)
    }
    val bitmap = onRoot().captureToImage().asAndroidBitmap()
    bitmap.captureRoboImage(path)
    bitmap.recycle()
}

private fun android.graphics.Bitmap.sampledPixels(): IntArray {
    val pixels = IntArray(width * height)
    getPixels(pixels, 0, width, 0, 0, width, height)
    val sample = IntArray((pixels.size + SAMPLE_STEP - 1) / SAMPLE_STEP)
    for (i in sample.indices) {
        sample[i] = pixels[i * SAMPLE_STEP]
    }
    return sample
}
