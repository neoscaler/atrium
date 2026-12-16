package app.atrium.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImmichVersionTest {

    @Test
    fun `parses v3 major minor patch object`() {
        val version = ImmichVersion.parse(
            """{"major":3,"minor":4,"patch":0,"prerelease":null}""",
        )
        assertEquals("v3.4.0", version)
        assertEquals(3, ImmichVersion.major(version))
        assertTrue(ImmichVersion.isSupported(version))
    }

    @Test
    fun `parses v3 prerelease`() {
        assertEquals(
            "v3.4.0-rc.1",
            ImmichVersion.parse("""{"major":3,"minor":4,"patch":0,"prerelease":1}"""),
        )
    }

    @Test
    fun `parses legacy v2 version string and rejects it`() {
        val version = ImmichVersion.parse("""{"version":"v2.3.1"}""")
        assertEquals("v2.3.1", version)
        assertFalse(ImmichVersion.isSupported(version))
    }

    @Test
    fun `unknown or unparseable version is rejected`() {
        assertEquals("unknown", ImmichVersion.parse("not json"))
        assertNull(ImmichVersion.major("unknown"))
        assertFalse(ImmichVersion.isSupported("unknown"))
    }

    @Test
    fun `version strings without v prefix are accepted`() {
        assertEquals(3, ImmichVersion.major("3.4.0"))
        assertTrue(ImmichVersion.isSupported("3.4.0"))
    }
}
