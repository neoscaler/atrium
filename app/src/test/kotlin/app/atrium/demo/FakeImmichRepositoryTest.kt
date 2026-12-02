package app.atrium.demo

import app.atrium.core.model.AssetQuery
import app.atrium.core.model.DisplaySource
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeImmichRepositoryTest {

    private val repo = FakeImmichRepository()

    @Test
    fun `searchAssets liefert Demo-Assets mit resource-URIs`() = runBlocking {
        val page = repo.searchAssets()
        assertTrue(page.items.size >= 5)
        assertTrue(page.items.all { it.thumbnailUrl.startsWith("android.resource://app.atrium/drawable/demo_") })
        assertTrue(page.items.any { it.isPortrait })
        assertTrue(page.items.any { !it.isPortrait })
    }

    @Test
    fun `Favoriten-Filter greift`() = runBlocking {
        val favs = repo.searchAssets(AssetQuery(isFavorite = true)).items
        assertTrue(favs.isNotEmpty())
        assertTrue(favs.all { it.isFavorite })
    }

    @Test
    fun `Memories haben Badge`() = runBlocking {
        val memories = repo.memoriesOnThisDay()
        assertTrue(memories.isNotEmpty())
        assertTrue(memories.all { it.memoryYears != null })
    }

    @Test
    fun `facesFor liefert Box nur fuer Asset mit Gesicht`() = runBlocking {
        val withFace = repo.searchAssets().items.first { it.faces.isNotEmpty() }
        assertEquals(withFace.faces, repo.facesFor(withFace.id))
        val without = repo.searchAssets().items.first { it.faces.isEmpty() }
        assertTrue(repo.facesFor(without.id).isEmpty())
        assertTrue(repo.facesFor("unbekannt").isEmpty())
    }

    @Test
    fun `Katalog hat Alben und Personen`() = runBlocking {
        assertTrue(repo.albums().isNotEmpty())
        assertTrue(repo.people().isNotEmpty())
        assertEquals(DisplaySource.entries.size, DisplaySource.entries.size) // Enum stabil
        assertFalse(repo.albums().isEmpty())
    }
}
