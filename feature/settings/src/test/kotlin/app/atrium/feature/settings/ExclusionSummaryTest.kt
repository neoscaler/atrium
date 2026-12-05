package app.atrium.feature.settings

import app.atrium.core.model.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExclusionSummaryTest {

    @Test
    fun `ohne Ausschluesse bleibt die Liste leer`() {
        val settings = AppSettings()

        assertTrue(settings.exclusionSummaryParts().isEmpty())
        assertFalse(settings.hasActiveExclusions)
    }

    @Test
    fun `nur das Jahr zaehlt als Ausschluss`() {
        val settings = AppSettings(takenFromYear = 2012)

        assertEquals(listOf(ExclusionPart.YEAR), settings.exclusionSummaryParts())
        assertTrue(settings.hasActiveExclusions)
    }

    @Test
    fun `alle Teile stehen in stabiler Reihenfolge`() {
        val settings = AppSettings(
            excludedTagIds = setOf("t1"),
            excludedPersonIds = setOf("p1"),
            excludedAlbumIds = setOf("a1"),
            minRating = 4,
            takenFromYear = 2012,
        )

        assertEquals(
            listOf(
                ExclusionPart.YEAR,
                ExclusionPart.RATING,
                ExclusionPart.ALBUMS,
                ExclusionPart.PEOPLE,
                ExclusionPart.TAGS,
            ),
            settings.exclusionSummaryParts(),
        )
    }

    @Test
    fun `Anzahl und Bewertung kommen aus der Ausschluss-Sicht`() {
        val settings = AppSettings(
            excludedAlbumIds = setOf("a1", "a2"),
            excludedPersonIds = setOf("p1"),
            excludedTagIds = setOf("t1", "t2", "t3"),
            minRating = 3,
            takenFromYear = 2010,
        )

        val exclusions = settings.exclusions

        assertEquals(2, exclusions.albumIds.size)
        assertEquals(1, exclusions.personIds.size)
        assertEquals(3, exclusions.tagIds.size)
        assertEquals(3, exclusions.minRating)
        assertEquals(2010, exclusions.beforeYear)
        assertEquals(6, exclusions.entryCount)
        assertTrue(exclusions.isActive)
    }

    @Test
    fun `Teil-Listen werden korrekt gezaehlt`() {
        val settings = AppSettings(excludedAlbumIds = setOf("a1"), excludedTagIds = setOf("t1"))

        assertEquals(2, settings.exclusions.entryCount)
        assertEquals(
            listOf(ExclusionPart.ALBUMS, ExclusionPart.TAGS),
            settings.exclusionSummaryParts(),
        )
    }
}
