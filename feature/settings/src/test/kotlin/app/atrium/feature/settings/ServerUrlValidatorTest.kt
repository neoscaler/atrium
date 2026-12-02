package app.atrium.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServerUrlValidatorTest {

    @Test
    fun normalizesHttpsUrl() {
        assertEquals("https://immich.example.com", ServerUrlValidator.normalize("https://immich.example.com"))
    }

    @Test
    fun stripsTrailingSlashAndWhitespace() {
        assertEquals("http://192.168.1.20:2283", ServerUrlValidator.normalize("  http://192.168.1.20:2283/  "))
    }

    @Test
    fun keepsPath() {
        assertEquals("https://example.com/immich", ServerUrlValidator.normalize("https://example.com/immich/"))
    }

    @Test
    fun rejectsBlank() {
        assertNull(ServerUrlValidator.normalize("   "))
    }

    @Test
    fun rejectsNonHttpScheme() {
        assertNull(ServerUrlValidator.normalize("ftp://192.168.1.20:2283"))
        assertNull(ServerUrlValidator.normalize("192.168.1.20:2283"))
    }

    @Test
    fun rejectsMissingHost() {
        assertNull(ServerUrlValidator.normalize("http://"))
        assertNull(ServerUrlValidator.normalize("https://example .com"))
    }
}
