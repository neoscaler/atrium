package app.atrium.feature.settings

import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.RGBLuminanceSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrPayloadParserTest {

    @Test
    fun `generated qr roundtrips through zxing decode and parser`() {
        val server = "https://immich.home.lan:2283"
        val key = "a1B2c3D4e5F6g7H8i9J0k1L2m3N4o5P6-_"
        val content = QrPayloadParser.buildLink(server, key)

        // so rendert SettingsScreen den QR — decodieren wie ein Scanner
        val size = 512
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
        val pixels = IntArray(size * size) { i ->
            if (matrix[i % size, i / size]) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        }
        val decoded = QRCodeReader()
            .decode(BinaryBitmap(HybridBinarizer(RGBLuminanceSource(size, size, pixels))))
            .text

        assertEquals(content, decoded)
        val parsed = QrPayloadParser.parse(decoded)
        assertEquals(server, parsed?.serverUrl)
        assertEquals(key, parsed?.apiKey)
    }

    @Test
    fun parsesDeepLink() {
        val result = QrPayloadParser.parse("atrium://setup?server=https%3A%2F%2Fimmich.local%3A2283&key=abc123")
        assertEquals("https://immich.local:2283", result?.serverUrl)
        assertEquals("abc123", result?.apiKey)
    }

    @Test
    fun parsesJson() {
        val result = QrPayloadParser.parse("""{"server":"http://192.168.1.20:2283","key":"k"}""")
        assertEquals("http://192.168.1.20:2283", result?.serverUrl)
        assertEquals("k", result?.apiKey)
    }

    @Test
    fun rejectsGarbage() {
        assertNull(QrPayloadParser.parse("https://example.com"))
        assertNull(QrPayloadParser.parse("atrium://setup?server=x"))
    }
}
