package app.atrium.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ServerConfigTest {
    @Test
    fun baseUrl_trimsWhitespaceAndTrailingSlash() {
        val config = ServerConfig(" https://immich.example.de/ ", "key")
        assertEquals("https://immich.example.de", config.baseUrl)
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankApiKey_rejected() {
        ServerConfig("https://immich.example.de", " ")
    }
}
