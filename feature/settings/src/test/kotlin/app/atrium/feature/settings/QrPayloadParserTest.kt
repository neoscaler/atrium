package app.atrium.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrPayloadParserTest {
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
