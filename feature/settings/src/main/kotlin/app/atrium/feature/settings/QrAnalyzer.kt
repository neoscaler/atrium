package app.atrium.feature.settings

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import app.atrium.core.common.AppLogger

/**
 * Scans camera frames for a QR code and reports the first hit once.
 * Runs on a background executor; [ImageProxy] is always closed.
 */
internal class QrAnalyzer(private val onResult: (String) -> Unit) : ImageAnalysis.Analyzer {

    private var delivered = false
    private var frames = 0

    override fun analyze(image: ImageProxy) {
        try {
            if (delivered) return
            if (frames++ % FRAME_INTERVAL != 0) return
            val plane = image.planes.firstOrNull() ?: return
            val rowStride = plane.rowStride
            val height = image.height
            if (rowStride < image.width || height <= 0) return
            val buffer = plane.buffer
            val data = ByteArray(minOf(buffer.remaining(), rowStride * height))
            buffer.rewind()
            buffer.get(data)
            val text = QrDecoder.decode(data, rowStride, image.width, height) ?: return
            delivered = true
            onResult(text)
        } catch (e: Exception) {
            AppLogger.e("QrScanner", "QR decode failed", e)
        } finally {
            image.close()
        }
    }

    private companion object {
        const val FRAME_INTERVAL = 3
    }
}
