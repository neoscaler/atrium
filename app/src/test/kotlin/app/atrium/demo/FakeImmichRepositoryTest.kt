package app.atrium.demo

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.atrium.core.model.AssetOrdering
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.MemoryKind
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FakeImmichRepositoryTest {

    private val repo = FakeImmichRepository(ApplicationProvider.getApplicationContext<Context>())

    @Test
    fun `searchAssets liefert Demo-Assets mit resource-URIs`() = runBlocking {
        val page = repo.searchAssets()
        assertTrue(page.items.size >= 5)
        assertTrue(page.items.all { it.thumbnailUrl.startsWith("android.resource://io.github.neoscaler.atrium/") })
        assertTrue(page.items.all { it.thumbnailUrl.substringAfterLast('/').toIntOrNull() != null })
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
    fun `Zeitschnitt blendet alte Demo-Assets aus`() = runBlocking {
        val items = repo.searchAssets(AssetQuery(takenAfter = "2024-01-01T00:00:00.000Z")).items
        assertEquals(setOf("demo-2", "demo-4", "demo-5"), items.map { it.id }.toSet())
    }

    @Test
    fun `Memories haben Badge`() = runBlocking {
        val memories = repo.memories(setOf(MemoryKind.ON_THIS_DAY))
        assertTrue(memories.isNotEmpty())
        assertTrue(memories.all { it.memoryYears != null })
    }

    @Test
    fun `Tags und beide Memory-Arten liefern Demo-Daten`() = runBlocking {
        assertTrue(repo.tags().isNotEmpty())
        assertTrue(repo.memories(MemoryKind.entries.toSet()).isNotEmpty())
        assertTrue(repo.memories(emptySet()).isEmpty())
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
        assertFalse(repo.albums().isEmpty())
    }

    @Test
    fun `Album-Suche liefert nur Mitglieder in Geschichte-Reihenfolge`() = runBlocking {
        val albums = repo.albums()
        assertEquals(listOf("demo-album-staedte", "demo-album-alpen"), albums.map { it.id })
        assertTrue(albums.all { it.coverUrl != null })
        assertTrue(albums.all { it.latestAssetAt != null })

        val items = repo.searchAssets(
            AssetQuery(albumIds = listOf("demo-album-alpen"), order = AssetOrdering.OLDEST_FIRST),
        ).items
        assertEquals(listOf("demo-3", "demo-6", "demo-1"), items.map { it.id })
    }
}
