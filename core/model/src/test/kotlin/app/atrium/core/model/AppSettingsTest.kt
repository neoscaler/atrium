package app.atrium.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSettingsTest {

    @Test
    fun default_startsWithNoFilterAndVideosOn() {
        val settings = AppSettings()

        assertFalse(settings.filter.isActive)
        assertTrue(settings.showVideos)
        assertEquals(5, settings.videoSharePercent)
        assertEquals(setOf(MemoryKind.ON_THIS_DAY), settings.memoryTypes)
    }

    @Test
    fun filter_collectsEveryNarrowingField() {
        val settings = AppSettings(
            albumIds = setOf("al1"),
            personIds = setOf("p1"),
            tagIds = setOf("t1"),
            favoritesOnly = true,
        )

        assertTrue(settings.filter.isActive)
        assertEquals(setOf("al1"), settings.filter.albumIds)
        assertEquals(setOf("p1"), settings.filter.personIds)
        assertEquals(setOf("t1"), settings.filter.tagIds)
        assertTrue(settings.filter.favoritesOnly)
    }

    @Test
    fun filter_withOnlyFavoritesIsActive() {
        assertTrue(AppSettings(favoritesOnly = true).filter.isActive)
    }

    @Test
    fun enablingMemoryType_addsItToTheMix() {
        val result = AppSettings().withMemoryKindToggled(MemoryKind.ON_THIS_DAY, true)

        assertEquals(setOf(MemoryKind.ON_THIS_DAY), result.memoryTypes)
    }

    @Test
    fun disablingLastMemoryType_turnsMemoriesOff() {
        val result = AppSettings(memoryTypes = setOf(MemoryKind.BIRTHDAY))
            .withMemoryKindToggled(MemoryKind.BIRTHDAY, false)

        assertTrue(result.memoryTypes.isEmpty())
    }

    @Test
    fun displayIntervalChoices_spanFiveSecondsToTenMinutes() {
        assertEquals(5, AppSettings.displayIntervalChoices.first())
        assertEquals(600, AppSettings.displayIntervalChoices.last())
        assertTrue(AppSettings().displayIntervalSeconds in AppSettings.displayIntervalChoices)
    }

    @Test
    fun nearestDisplayInterval_snapsFreeValuesOntoTheLadder() {
        assertEquals(10, AppSettings.nearestDisplayInterval(8))
        assertEquals(30, AppSettings.nearestDisplayInterval(45))
        assertEquals(600, AppSettings.nearestDisplayInterval(3_600))
        assertEquals(5, AppSettings.nearestDisplayInterval(1))
    }

    @Test
    fun collapseSources_keepsOneGroupWithAllOfItsEntries() {
        val album = AppSettings(
            albumIds = setOf("al1", "al2"),
            personIds = setOf("p1"),
            tagIds = setOf("t1"),
            favoritesOnly = true,
        ).collapseSources()
        assertEquals(setOf("al1", "al2"), album.albumIds)
        assertTrue(album.personIds.isEmpty())
        assertTrue(album.tagIds.isEmpty())
        assertFalse(album.favoritesOnly)

        val person = AppSettings(personIds = setOf("p1", "p2"), tagIds = setOf("t1")).collapseSources()
        assertEquals(setOf("p1", "p2"), person.personIds)
        assertTrue(person.tagIds.isEmpty())

        val tag = AppSettings(tagIds = setOf("t1", "t2"), favoritesOnly = true).collapseSources()
        assertEquals(setOf("t1", "t2"), tag.tagIds)
        assertFalse(tag.favoritesOnly)

        val favorites = AppSettings(favoritesOnly = true).collapseSources()
        assertTrue(favorites.albumIds.isEmpty())
        assertTrue(favorites.favoritesOnly)

        val none = AppSettings().collapseSources()
        assertFalse(none.filter.isActive)
    }
}
