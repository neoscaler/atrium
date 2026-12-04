package app.atrium.core.model

import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DateWindowTest {

    @Test
    fun `Jahresbeginn folgt der Geraetezeitzone`() {
        assertEquals("2008-01-01T00:00:00Z", yearStartIso(2008, ZoneOffset.UTC))
        assertEquals("2007-12-31T23:00:00Z", yearStartIso(2008, ZoneId.of("Europe/Berlin")))
    }

    @Test
    fun `Aufnahmezeit wird als Instant gelesen`() {
        assertEquals(
            Instant.parse("2008-01-01T00:00:00Z"),
            captureInstant("2008-01-01T00:00:00.000Z", ZoneOffset.UTC),
        )
        assertEquals(
            Instant.parse("2008-01-01T00:00:00Z"),
            captureInstant("2008-01-01T02:00:00.000+02:00", ZoneOffset.UTC),
        )
        assertEquals(
            Instant.parse("2008-01-01T00:00:00Z"),
            captureInstant("2008-01-01T00:00:00", ZoneOffset.UTC),
        )
        assertNull(captureInstant(null))
        assertNull(captureInstant("not a date"))
    }
}
