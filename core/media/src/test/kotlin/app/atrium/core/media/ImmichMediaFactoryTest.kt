package app.atrium.core.media

import app.atrium.core.model.ServerConfig
import okhttp3.Request
import okio.Path.Companion.toOkioPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImmichMediaFactoryTest {

    private fun request(url: String) = Request.Builder().url(url).build()

    @Test
    fun `authFor extrahiert Host ohne Port und Slash`() {
        assertEquals(
            "192.168.1.20" to "secret",
            authFor(ServerConfig("http://192.168.1.20:2283/", "secret")),
        )
        assertEquals(
            "immich.lan" to "secret",
            authFor(ServerConfig("https://immich.lan", "secret")),
        )
    }

    @Test
    fun `x-api-key nur an den Immich-Host`() {
        val auth = "immich.lan" to "secret"
        val own = request("http://immich.lan:2283/api/assets/abc/thumbnail?size=preview").withApiKey(auth)
        assertEquals("secret", own.header("x-api-key"))

        val other = request("https://example.com/api/assets/abc/thumbnail").withApiKey(auth)
        assertNull(other.header("x-api-key"))
    }

    @Test
    fun `ohne Auth kein Header`() {
        assertNull(request("http://immich.lan:2283/api/x").withApiKey(null).header("x-api-key"))
    }

    @Test
    fun `disk cache hat ein Directory gesetzt`() {
        val dir = java.io.File(System.getProperty("java.io.tmpdir"), "atrium-test-cache").toOkioPath()
        assertEquals(dir, buildDiskCache(dir).directory)
    }
}
