package app.atrium.feature.player

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.Album
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.DisplaySource
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.core.model.Person
import app.atrium.domain.ImmichRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AssetFeedTest {

    private class FakeRepo(
        val queries: MutableList<AssetQuery> = mutableListOf(),
        val search: (AssetQuery) -> List<MediaAsset> = { emptyList() },
        val memories: List<MediaAsset> = emptyList(),
    ) : ImmichRepository {
        override suspend fun albums(): List<Album> = emptyList()
        override suspend fun people(): List<Person> = emptyList()
        override suspend fun searchAssets(query: AssetQuery): AssetPage {
            queries += query
            return AssetPage(search(query), null)
        }
        override suspend fun facesFor(assetId: String): List<FaceBox> = emptyList()
        override suspend fun memoriesOnThisDay(): List<MediaAsset> = memories
    }

    private fun asset(id: String, takenAt: String? = null, badge: String? = null) = MediaAsset(
        id = id,
        kind = MediaKind.IMAGE,
        width = 100,
        height = 100,
        takenAt = takenAt,
        isFavorite = false,
        city = null,
        country = null,
        latitude = null,
        longitude = null,
        memoryBadge = badge,
        thumbnailUrl = "t",
        originalUrl = "o",
        videoUrl = null,
    )

    private fun feed(repo: ImmichRepository) = AssetFeed(repo, AppDispatchers())

    @Test
    fun `ALL ist exklusiv und Memories kommen bei shuffle zuerst`() = runBlocking {
        val memories = (1..5).map { asset("m$it", badge = "$it years ago") }
        val repo = FakeRepo(
            search = { q -> if (q.isFavorite == true) emptyList() else listOf(asset("a1"), asset("a2")) },
            memories = memories,
        )
        val settings = AppSettings(
            shuffle = true,
            sources = setOf(DisplaySource.ALL, DisplaySource.ALBUMS, DisplaySource.PEOPLE, DisplaySource.FAVORITES, DisplaySource.MEMORIES),
            albumIds = setOf("al1"),
            personIds = setOf("p1"),
        )
        val result = feed(repo).load(settings).getOrThrow()

        assertEquals(1, repo.queries.size)
        assertNull(repo.queries[0].isFavorite)
        assertEquals(7, result.size)
        assertEquals(listOf("m1", "m2", "m3"), result.take(3).map { it.id })
    }

    @Test
    fun `Quellen werden nach Gewichtung begrenzt`() = runBlocking {
        val repo = FakeRepo(search = { emptyList() })
        val settings = AppSettings(
            shuffle = true,
            sources = setOf(DisplaySource.FAVORITES, DisplaySource.ALBUMS, DisplaySource.PEOPLE),
            albumIds = setOf("al1"),
            personIds = setOf("p1"),
        )
        feed(repo).load(settings).getOrThrow()

        assertEquals(setOf(75L, 100L, 75L), repo.queries.map { it.size }.toSet())
    }

    @Test
    fun `ALBUMS ohne albumIds liefert keine unfilterte Suche`() = runBlocking {
        val repo = FakeRepo(search = { listOf(asset("a1")) })
        val settings = AppSettings(sources = setOf(DisplaySource.ALBUMS))
        val result = feed(repo).load(settings).getOrThrow()

        assertTrue(repo.queries.isEmpty())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `shuffle aus sortiert chronologisch neueste zuerst`() = runBlocking {
        val repo = FakeRepo(search = {
            listOf(asset("old", "2024-01-01T00:00:00Z"), asset("new", "2026-06-01T00:00:00Z"), asset("none"))
        })
        val settings = AppSettings(shuffle = false, sources = setOf(DisplaySource.ALL))
        val result = feed(repo).load(settings).getOrThrow()

        assertEquals(listOf("new", "old", "none"), result.map { it.id })
    }

    @Test
    fun `Duplikat zwischen ALL und Memories behaelt Badge`() = runBlocking {
        val repo = FakeRepo(
            search = { listOf(asset("dup"), asset("only")) },
            memories = listOf(asset("dup", badge = "3 years ago")),
        )
        val settings = AppSettings(
            shuffle = false,
            sources = setOf(DisplaySource.ALL, DisplaySource.MEMORIES),
        )
        val result = feed(repo).load(settings).getOrThrow()

        assertEquals(2, result.size)
        assertEquals("3 years ago", result.first { it.id == "dup" }.memoryBadge)
    }
}
