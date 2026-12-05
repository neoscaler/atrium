package app.atrium.feature.settings

import app.atrium.core.model.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SourceSelectionTest {

    @Test
    fun `mehrere Alben sammeln sich in einer Gruppe`() {
        val first = AppSettings().toggleAlbum("a1", true)
        val both = first.toggleAlbum("a2", true)

        assertEquals(setOf("a1", "a2"), both.albumIds)
        assertEquals(both, AppSettings(albumIds = setOf("a1", "a2")))
    }

    @Test
    fun `Alben loeschen behaelt die anderen`() {
        val result = AppSettings(albumIds = setOf("a1", "a2")).toggleAlbum("a1", false)

        assertEquals(setOf("a2"), result.albumIds)
    }

    @Test
    fun `Wechsel der Gruppe leert die vorherigen Gruppen`() {
        val withAlbums = AppSettings(albumIds = setOf("a1"), personIds = setOf("p1")).toggleTag("t1", true)
        assertEquals(setOf("t1"), withAlbums.tagIds)
        assertTrue(withAlbums.albumIds.isEmpty())
        assertTrue(withAlbums.personIds.isEmpty())

        val withPerson = AppSettings(tagIds = setOf("t1"), favoritesOnly = true).togglePerson("p1", true)
        assertEquals(setOf("p1"), withPerson.personIds)
        assertTrue(withPerson.tagIds.isEmpty())
        assertFalse(withPerson.favoritesOnly)
    }

    @Test
    fun `Favoriten schliessen Gruppen aus`() {
        val favorites = AppSettings(albumIds = setOf("a1"), personIds = setOf("p1")).selectFavorites(true)

        assertTrue(favorites.favoritesOnly)
        assertTrue(favorites.albumIds.isEmpty())
        assertTrue(favorites.personIds.isEmpty())
        assertFalse(favorites.hasNoSource)
    }

    @Test
    fun `ganze Bibliothek leert jede Gruppe`() {
        val library = AppSettings(
            albumIds = setOf("a1"),
            personIds = setOf("p1"),
            tagIds = setOf("t1"),
            favoritesOnly = true,
        ).selectWholeLibrary()

        assertTrue(library.hasNoSource)
        assertFalse(library.filter.isActive)
    }

    @Test
    fun `sourceType leitet die aktive Gruppe ab`() {
        assertEquals(SourceType.LIBRARY, AppSettings().sourceType())
        assertEquals(SourceType.FAVORITES, AppSettings(favoritesOnly = true).sourceType())
        assertEquals(SourceType.ALBUMS, AppSettings(albumIds = setOf("a1", "a2")).sourceType())
        assertEquals(SourceType.PEOPLE, AppSettings(personIds = setOf("p1")).sourceType())
        assertEquals(SourceType.TAGS, AppSettings(tagIds = setOf("t1")).sourceType())
    }

    @Test
    fun `countFor zaehlt nur Eintraege der Gruppe`() {
        val settings = AppSettings(albumIds = setOf("a1", "a2"), personIds = setOf("p1"))
        assertEquals(2, settings.countFor(SourceType.ALBUMS))
        assertEquals(1, settings.countFor(SourceType.PEOPLE))
        assertNull(settings.countFor(SourceType.TAGS))
        assertNull(settings.countFor(SourceType.LIBRARY))
        assertNull(settings.countFor(SourceType.FAVORITES))
    }

    @Test
    fun `hasNoSource unterscheidet Auswahl von leerer Gruppe`() {
        assertTrue(AppSettings().hasNoSource)
        assertFalse(AppSettings(albumIds = setOf("a1")).hasNoSource)
        assertFalse(AppSettings(favoritesOnly = true).hasNoSource)
    }

    @Test
    fun `Ausschluss-Toggles sammeln und entfernen unabhaengig voneinander`() {
        val settings = AppSettings(albumIds = setOf("keep"))
            .toggleExcludedAlbum("a1", true)
            .toggleExcludedPerson("p1", true)
            .toggleExcludedTag("t1", true)

        assertEquals(setOf("a1"), settings.excludedAlbumIds)
        assertEquals(setOf("p1"), settings.excludedPersonIds)
        assertEquals(setOf("t1"), settings.excludedTagIds)

        val removed = settings
            .toggleExcludedAlbum("a1", false)
            .toggleExcludedPerson("p1", false)
            .toggleExcludedTag("t1", false)

        assertTrue(removed.excludedAlbumIds.isEmpty())
        assertTrue(removed.excludedPersonIds.isEmpty())
        assertTrue(removed.excludedTagIds.isEmpty())
    }

    @Test
    fun `Ausschluss-Toggles lassen die gewaehlte Quelle unberuehrt`() {
        val settings = AppSettings(albumIds = setOf("a1"), favoritesOnly = false)
            .toggleExcludedPerson("p1", true)

        assertEquals(setOf("a1"), settings.albumIds)
        assertTrue(settings.personIds.isEmpty())
        assertTrue(settings.tagIds.isEmpty())
        assertFalse(settings.favoritesOnly)
    }
}
