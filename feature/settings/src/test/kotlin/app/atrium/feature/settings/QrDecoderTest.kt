package app.atrium.feature.settings

import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrDecoderTest {

    private fun qrLuminance(content: String, size: Int = 240, rowStride: Int = size): ByteArray {
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
        val data = ByteArray(rowStride * size) { 0xFF.toByte() }
        for (y in 0 until size) {
            for (x in 0 until size) {
                data[y * rowStride + x] = if (matrix[x, y]) 0 else 0xFF.toByte()
            }
        }
        return data
    }

    @Test
    fun `decodes a generated qr code`() {
        val content = "atrium://setup?server=https%3A%2F%2Fimmich.home.lan%3A2283&key=abc123"
        val data = qrLuminance(content)
        assertEquals(content, QrDecoder.decode(data, 240, 240, 240))
    }

    @Test
    fun `ignores row padding from the camera stride`() {
        val content = "atrium://setup?key=abc123"
        val data = qrLuminance(content, rowStride = 256)
        assertEquals(content, QrDecoder.decode(data, 256, 240, 240))
    }

    @Test
    fun `returns null for blank frames`() {
        assertNull(QrDecoder.decode(ByteArray(240 * 240) { 0xFF.toByte() }, 240, 240, 240))
    }
}
