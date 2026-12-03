package app.atrium.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSettingsTest {

    @Test
    fun default_showsEverything() {
        assertTrue(AppSettings().showsEverything)
    }

    @Test
    fun selectingCategory_keepsOtherPoolSources() {
        val before = AppSettings(sources = setOf(DisplaySource.ALBUMS))

        val result = before.withSourceToggled(DisplaySource.PEOPLE, true)

        assertEquals(setOf(DisplaySource.ALBUMS, DisplaySource.PEOPLE), result.sources)
        assertFalse(result.showsEverything)
    }

    @Test
    fun disablingPoolSource_keepsMemories() {
        val before = AppSettings(sources = POOL_SOURCES + DisplaySource.MEMORIES)

        val result = before.withSourceToggled(DisplaySource.ALBUMS, false)

        assertEquals((POOL_SOURCES - DisplaySource.ALBUMS) + DisplaySource.MEMORIES, result.sources)
        assertFalse(result.showsEverything)
    }

    @Test
    fun enablingAllPoolSources_showsEverything() {
        val before = AppSettings(sources = setOf(DisplaySource.ALBUMS))

        val result = before.withSourceToggled(DisplaySource.PEOPLE, true)
            .withSourceToggled(DisplaySource.FAVORITES, true)
            .withSourceToggled(DisplaySource.TAGS, true)

        assertEquals(POOL_SOURCES, result.sources)
        assertTrue(result.showsEverything)
    }

    @Test
    fun disablingLastPoolSource_fallsBackToFavorites() {
        val before = AppSettings(sources = setOf(DisplaySource.ALBUMS))

        val result = before.withSourceToggled(DisplaySource.ALBUMS, false)

        assertEquals(setOf(DisplaySource.FAVORITES), result.sources)
    }

    @Test
    fun enablingMemories_seedsDefaultType() {
        val before = AppSettings(memoryTypes = emptySet())

        val result = before.withSourceToggled(DisplaySource.MEMORIES, true)

        assertTrue(DisplaySource.MEMORIES in result.sources)
        assertEquals(setOf(MemoryKind.ON_THIS_DAY), result.memoryTypes)
    }

    @Test
    fun disablingMemories_keepsSelectedTypes() {
        val before = AppSettings(
            sources = setOf(DisplaySource.MEMORIES),
            memoryTypes = setOf(MemoryKind.ON_THIS_DAY, MemoryKind.BIRTHDAY),
        )

        val result = before.withSourceToggled(DisplaySource.MEMORIES, false)

        assertEquals(setOf(DisplaySource.FAVORITES), result.sources)
        assertEquals(before.memoryTypes, result.memoryTypes)
    }

    @Test
    fun clearingLastMemoryType_disablesMemories() {
        val before = AppSettings(
            sources = POOL_SOURCES + DisplaySource.MEMORIES,
            memoryTypes = setOf(MemoryKind.BIRTHDAY),
        )

        val result = before.withMemoryKindToggled(MemoryKind.BIRTHDAY, false)

        assertEquals(POOL_SOURCES, result.sources)
        assertTrue(result.memoryTypes.isEmpty())
    }

    @Test
    fun enablingMemoryType_keepsMemoriesOff() {
        val result = AppSettings()
            .withMemoryKindToggled(MemoryKind.BIRTHDAY, true)

        assertEquals(setOf(MemoryKind.ON_THIS_DAY, MemoryKind.BIRTHDAY), result.memoryTypes)
        assertFalse(DisplaySource.MEMORIES in result.sources)
    }
}
