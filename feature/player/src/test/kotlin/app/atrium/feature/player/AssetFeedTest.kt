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
import app.atrium.core.model.MediaSourceKind
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.Person
import app.atrium.core.model.Tag
import app.atrium.domain.ImmichRepository
import kotlin.random.Random
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AssetFeedTest {

    private class FakeRepo(
        val queries: MutableList<AssetQuery> = mutableListOf(),
        val catalogs: MutableList<String> = mutableListOf(),
        val search: (AssetQuery) -> List<MediaAsset> = { emptyList() },
        val memories: List<MediaAsset> = emptyList(),
        val albumCatalog: List<Album> = emptyList(),
        val personCatalog: List<Person> = emptyList(),
        val tagCatalog: List<Tag> = emptyList(),
    ) : ImmichRepository {
        override suspend fun albums(): List<Album> {
            catalogs += "albums"
            return albumCatalog
        }

        override suspend fun people(): List<Person> {
            catalogs += "people"
            return personCatalog
        }

        override suspend fun tags(): List<Tag> {
            catalogs += "tags"
            return tagCatalog
        }

        override suspend fun searchAssets(query: AssetQuery): AssetPage {
            queries += query
            return AssetPage(search(query), null)
        }

        override suspend fun facesFor(assetId: String): List<FaceBox> = emptyList()

        override suspend fun memories(types: Set<MemoryKind>): List<MediaAsset> = memories
    }

    private fun asset(
        id: String,
        takenAt: String? = null,
        badge: Int? = null,
        favorite: Boolean = false,
        kind: MediaKind = MediaKind.IMAGE,
    ) = MediaAsset(
        id = id,
        kind = kind,
        width = 100,
        height = 100,
        takenAt = takenAt,
        isFavorite = favorite,
        city = null,
        country = null,
        latitude = null,
        longitude = null,
        memoryYears = badge,
        thumbnailUrl = "t",
        originalUrl = "o",
        videoUrl = if (kind == MediaKind.VIDEO) "v" else null,
    )

    private fun feed(repo: ImmichRepository) = AssetFeed(repo, AppDispatchers())

    @Test
    fun `ALL ist exklusiv und ignoriert die anderen Quellen`() = runBlocking {
        val repo = FakeRepo(search = { listOf(asset("a1")) })
        val settings = AppSettings(
            sources = setOf(
                DisplaySource.ALL,
                DisplaySource.ALBUMS,
                DisplaySource.PEOPLE,
                DisplaySource.TAGS,
                DisplaySource.FAVORITES,
                DisplaySource.MEMORIES,
            ),
            albumIds = setOf("al1"),
            personIds = setOf("p1"),
            tagIds = setOf("t1"),
        )
        val result = feed(repo).load(settings, Random(1)).getOrThrow()

        assertEquals(1, repo.queries.size)
        val query = repo.queries.single()
        assertEquals(MediaKind.IMAGE, query.mediaKind)
        assertEquals(AssetFeed.QUERY_SIZE, query.size)
        assertNull(query.albumIds)
        assertNull(query.personIds)
        assertNull(query.tagIds)
        assertNull(query.hasAlbums)
        assertNull(query.hasPeople)
        assertNull(query.hasTags)
        assertNull(query.isFavorite)
        assertTrue(repo.catalogs.isEmpty())
        assertEquals(listOf("a1"), result.map { it.id })
        assertEquals(MediaSourceKind.POOL, result.single().source?.kind)
    }

    @Test
    fun `Quellen ohne Auswahl fragen nach allen Objekten`() = runBlocking {
        val repo = FakeRepo()

        feed(repo).load(AppSettings(sources = setOf(DisplaySource.ALBUMS)), Random(1))
        feed(repo).load(AppSettings(sources = setOf(DisplaySource.PEOPLE)), Random(1))
        feed(repo).load(AppSettings(sources = setOf(DisplaySource.TAGS)), Random(1))

        assertEquals(3, repo.queries.size)
        assertTrue(repo.queries[0].hasAlbums == true)
        assertNull(repo.queries[0].albumIds)
        assertEquals(MediaKind.IMAGE, repo.queries[0].mediaKind)
        assertTrue(repo.queries[1].hasPeople == true)
        assertNull(repo.queries[1].personIds)
        assertTrue(repo.queries[2].hasTags == true)
        assertNull(repo.queries[2].tagIds)
        assertTrue(repo.catalogs.isEmpty())
    }

    @Test
    fun `Videoabfragen folgen showVideos und Anteil`() = runBlocking {
        val off = FakeRepo()
        feed(off).load(AppSettings(sources = setOf(DisplaySource.ALL), showVideos = false), Random(1))
        assertEquals(listOf(MediaKind.IMAGE), off.queries.map { it.mediaKind })

        val on = FakeRepo()
        feed(on).load(
            AppSettings(sources = setOf(DisplaySource.ALL), showVideos = true, videoSharePercent = 10),
            Random(1),
        )
        assertEquals(listOf(MediaKind.IMAGE, MediaKind.VIDEO), on.queries.map { it.mediaKind })

        val only = FakeRepo()
        feed(only).load(
            AppSettings(sources = setOf(DisplaySource.ALL), showVideos = true, videoSharePercent = 100),
            Random(1),
        )
        assertEquals(listOf(MediaKind.VIDEO), only.queries.map { it.mediaKind })
    }

    @Test
    fun `Memory gewinnt Dedup und behaelt Badge und Label`() = runBlocking {
        val repo = FakeRepo(
            search = { listOf(asset("dup", favorite = true), asset("fav", favorite = true)) },
            memories = listOf(asset("dup", badge = 4)),
        )
        val settings = AppSettings(
            shuffle = false,
            sources = setOf(DisplaySource.FAVORITES, DisplaySource.MEMORIES),
        )
        val result = feed(repo).load(settings, Random(1)).getOrThrow()

        assertEquals(2, result.size)
        val dup = result.single { it.id == "dup" }
        assertEquals(4, dup.memoryYears)
        assertEquals(MediaSourceKind.MEMORY, dup.source?.kind)
        assertEquals(MediaSourceKind.FAVORITE, result.single { it.id == "fav" }.source?.kind)
        assertNull(result.single { it.id == "fav" }.memoryYears)
    }

    @Test
    fun `Einzelne Auswahl setzt Label aus dem Katalog`() = runBlocking {
        val repo = FakeRepo(
            search = { listOf(asset("a1")) },
            albumCatalog = listOf(Album("al1", "Trips", 3)),
            personCatalog = listOf(Person("p1", "Ada")),
            tagCatalog = listOf(Tag("t1", "Sunset")),
        )

        val album = feed(repo).load(
            AppSettings(sources = setOf(DisplaySource.ALBUMS), albumIds = setOf("al1")),
            Random(1),
        ).getOrThrow()
        val person = feed(repo).load(
            AppSettings(sources = setOf(DisplaySource.PEOPLE), personIds = setOf("p1")),
            Random(1),
        ).getOrThrow()
        val tag = feed(repo).load(
            AppSettings(sources = setOf(DisplaySource.TAGS), tagIds = setOf("t1")),
            Random(1),
        ).getOrThrow()

        assertEquals(MediaSourceKind.ALBUM, album.single().source?.kind)
        assertEquals("Trips", album.single().source?.label)
        assertEquals(MediaSourceKind.PERSON, person.single().source?.kind)
        assertEquals("Ada", person.single().source?.label)
        assertEquals(MediaSourceKind.TAG, tag.single().source?.kind)
        assertEquals("Sunset", tag.single().source?.label)

        val many = feed(repo).load(
            AppSettings(sources = setOf(DisplaySource.ALBUMS), albumIds = setOf("al1", "al2")),
            Random(1),
        ).getOrThrow()
        assertNull(many.single().source?.label)
    }

    @Test
    fun `Shuffle bringt Memories und Favoriten in die erste Haelfte`() = runBlocking {
        val pool = (1..400).map { i -> asset("p$i", takenAt = "2020-01-01T00:00:00Z", favorite = i <= 12) }
        val memories = (1..3).map { asset("m$it", badge = it) }
        val repo = FakeRepo(search = { pool }, memories = memories)
        val settings = AppSettings(
            shuffle = true,
            sources = setOf(DisplaySource.ALL, DisplaySource.FAVORITES, DisplaySource.MEMORIES),
        )

        for (seed in 1..8) {
            val result = feed(repo).load(settings, Random(seed)).getOrThrow()

            assertEquals(403, result.size)
            assertEquals(403, result.map { it.id }.toSet().size)
            assertEquals(3, result.count { it.source?.kind == MediaSourceKind.MEMORY })

            val firstHalf = result.take(result.size / 2)
            assertTrue(
                "seed $seed ohne Memory in der ersten Hälfte",
                firstHalf.any { it.source?.kind == MediaSourceKind.MEMORY },
            )
            assertTrue(
                "seed $seed ohne Favorit in der ersten Hälfte",
                firstHalf.any { it.source?.kind == MediaSourceKind.FAVORITE },
            )
        }
    }

    @Test
    fun `Shuffle aus sortiert chronologisch mit leeren Werten zuletzt`() = runBlocking {
        val repo = FakeRepo(
            search = { q ->
                if (q.isFavorite == true) emptyList()
                else listOf(
                    asset("old", "2024-01-01T00:00:00Z"),
                    asset("new", "2026-06-01T00:00:00Z"),
                    asset("none"),
                )
            },
            memories = listOf(asset("mem", "2024-06-01T00:00:00Z", badge = 2)),
        )
        val settings = AppSettings(
            shuffle = false,
            sources = setOf(DisplaySource.ALL, DisplaySource.MEMORIES),
        )
        val result = feed(repo).load(settings, Random(1)).getOrThrow()

        assertEquals(listOf("new", "mem", "old", "none"), result.map { it.id })
    }

    @Test
    fun `Videos werden im festen Abstand eingestreut`() = runBlocking {
        val repo = FakeRepo(search = { q ->
            if (q.mediaKind == MediaKind.VIDEO) {
                (1..2).map { asset("v$it", kind = MediaKind.VIDEO) }
            } else {
                (1..6).map { asset("i$it") }
            }
        })
        val settings = AppSettings(
            shuffle = false,
            sources = setOf(DisplaySource.ALL),
            showVideos = true,
            videoSharePercent = 50,
        )
        val result = feed(repo).load(settings, Random(1)).getOrThrow()

        assertEquals(12, result.size)
        assertEquals(listOf(0, 2, 4, 6, 8, 10), result.indices.filter { result[it].kind == MediaKind.VIDEO })
        assertTrue(result.filter { it.kind == MediaKind.VIDEO }.all { it.source?.kind == MediaSourceKind.VIDEO })

        val only = feed(repo).load(settings.copy(videoSharePercent = 100), Random(1)).getOrThrow()
        assertEquals(2, only.size)
        assertTrue(only.all { it.kind == MediaKind.VIDEO })

        val zero = FakeRepo(search = { listOf(asset("i1")) })
        val none = feed(zero).load(settings.copy(videoSharePercent = 0), Random(1)).getOrThrow()
        assertEquals(listOf(MediaKind.IMAGE), zero.queries.map { it.mediaKind })
        assertEquals(listOf("i1"), none.map { it.id })
    }
}
