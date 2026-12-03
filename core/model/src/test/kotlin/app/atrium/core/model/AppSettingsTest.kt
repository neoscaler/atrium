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
}
