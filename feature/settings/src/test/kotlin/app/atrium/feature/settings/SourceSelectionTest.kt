package app.atrium.feature.settings

import app.atrium.core.model.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun `hasNoSource unterscheidet Auswahl von leerer Gruppe`() {
        assertTrue(AppSettings().hasNoSource)
        assertFalse(AppSettings(albumIds = setOf("a1")).hasNoSource)
        assertFalse(AppSettings(favoritesOnly = true).hasNoSource)
    }
}
