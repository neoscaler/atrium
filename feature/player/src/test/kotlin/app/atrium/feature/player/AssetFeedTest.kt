package app.atrium.feature.player

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.Album
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.FaceBox
import app.atrium.core.model.LibraryStats
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaFilter
import app.atrium.core.model.MediaKind
import app.atrium.core.model.MediaSourceKind
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.Person
import app.atrium.core.model.PoolMix
import app.atrium.core.model.Tag
import app.atrium.core.model.yearStartIso
import app.atrium.domain.ImmichRepository
import java.time.LocalDateTime
import kotlin.random.Random
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AssetFeedTest {

    private class FakeRepo(
        val queries: MutableList<AssetQuery> = mutableListOf(),
        val randomQueries: MutableList<AssetQuery> = mutableListOf(),
        val catalogs: MutableList<String> = mutableListOf(),
        var memoryCalls: Int = 0,
        val search: (AssetQuery) -> List<MediaAsset> = { emptyList() },
        val searchPage: ((AssetQuery) -> AssetPage)? = null,
        val random: (AssetQuery) -> List<MediaAsset> = { emptyList() },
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
            return searchPage?.invoke(query) ?: AssetPage(search(query), null)
        }

        override suspend fun randomAssets(query: AssetQuery): List<MediaAsset> {
            randomQueries += query
            return random(query)
        }

        override suspend fun facesFor(assetId: String): List<FaceBox> = emptyList()

        override suspend fun memories(types: Set<MemoryKind>): List<MediaAsset> {
            memoryCalls++
            return memories
        }

        override suspend fun statistics(filter: MediaFilter): LibraryStats =
            LibraryStats(total = 0, images = 0, videos = 0, poolTotal = 0)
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

    private suspend fun AssetFeed.firstPage(
        settings: AppSettings,
        random: Random = Random(1),
        now: LocalDateTime = LocalDateTime.now(),
    ): List<MediaAsset> = session(settings, random, now).nextPage().getOrThrow().assets

    private fun imagesOnly(vararg assets: MediaAsset) = FakeRepo(
        search = { query -> if (query.mediaKind == MediaKind.VIDEO) emptyList() else assets.toList() },
    )

    @Test
    fun `ohne Filter wird die ganze Bibliothek abgefragt`() = runBlocking {
        val repo = imagesOnly(asset("a1"))
        val result = feed(repo).firstPage(AppSettings())

        assertEquals(listOf(MediaKind.IMAGE, MediaKind.VIDEO), repo.queries.map { it.mediaKind })
        repo.queries.forEach { query ->
            assertNull(query.albumIds)
            assertNull(query.personIds)
            assertNull(query.tagIds)
            assertNull(query.isFavorite)
        }
        assertTrue(repo.catalogs.isEmpty())
        assertEquals(listOf("a1"), result.map { it.id })
        assertEquals(MediaSourceKind.POOL, result.single().source?.kind)
    }

    @Test
    fun `mehrere Filter werden geschnitten statt gemischt`() = runBlocking {
        val repo = imagesOnly(asset("a1"))
        val settings = AppSettings(
            albumIds = setOf("al1", "al2"),
            personIds = setOf("p1"),
            tagIds = setOf("t1"),
            favoritesOnly = true,
            showVideos = false,
        )
        feed(repo).firstPage(settings)

        val query = repo.queries.single()
        assertEquals(listOf("al1", "al2"), query.albumIds)
        assertEquals(listOf("p1"), query.personIds)
        assertEquals(listOf("t1"), query.tagIds)
        assertEquals(true, query.isFavorite)
        assertEquals(MediaKind.IMAGE, query.mediaKind)
        assertEquals(AssetFeed.RECENT_PART.toLong(), query.size)
        assertNull(query.hasAlbums)
    }

    @Test
    fun `einzelne Auswahl setzt Label aus dem Katalog`() = runBlocking {
        val repo = FakeRepo(
            search = { listOf(asset("a1")) },
            albumCatalog = listOf(Album("al1", "Trips", 3)),
            personCatalog = listOf(Person("p1", "Ada")),
            tagCatalog = listOf(Tag("t1", "Sunset")),
        )

        val album = feed(repo).firstPage(AppSettings(albumIds = setOf("al1")))
        val person = feed(repo).firstPage(AppSettings(personIds = setOf("p1")))
        val tag = feed(repo).firstPage(AppSettings(tagIds = setOf("t1")))

        assertEquals(MediaSourceKind.ALBUM, album.single().source?.kind)
        assertEquals("Trips", album.single().source?.label)
        assertEquals(MediaSourceKind.PERSON, person.single().source?.kind)
        assertEquals("Ada", person.single().source?.label)
        assertEquals(MediaSourceKind.TAG, tag.single().source?.kind)
        assertEquals("Sunset", tag.single().source?.label)

        val many = feed(repo).firstPage(AppSettings(albumIds = setOf("al1", "al2")))
        assertEquals(MediaSourceKind.ALBUM, many.single().source?.kind)
        assertNull(many.single().source?.label)
    }

    @Test
    fun `Favoriten-Filter setzt Favorite-Badge`() = runBlocking {
        val repo = imagesOnly(asset("a1", favorite = true))
        val result = feed(repo).firstPage(AppSettings(favoritesOnly = true))

        assertEquals(MediaSourceKind.FAVORITE, result.single().source?.kind)
        assertEquals(true, repo.queries.first().isFavorite)
    }

    @Test
    fun `Videoabfragen folgen showVideos und Anteil`() = runBlocking {
        val off = FakeRepo(search = { listOf(asset("i1")) })
        feed(off).firstPage(AppSettings(showVideos = false))
        assertEquals(listOf(MediaKind.IMAGE), off.queries.map { it.mediaKind })

        val on = FakeRepo(search = { listOf(asset("i1")) })
        feed(on).firstPage(AppSettings(showVideos = true, videoSharePercent = 10))
        assertEquals(listOf(MediaKind.IMAGE, MediaKind.VIDEO), on.queries.map { it.mediaKind })

        val only = FakeRepo(search = { listOf(asset("v1", kind = MediaKind.VIDEO)) })
        feed(only).firstPage(AppSettings(showVideos = true, videoSharePercent = 100))
        assertEquals(listOf(MediaKind.VIDEO), only.queries.map { it.mediaKind })
    }

    @Test
    fun `Poolabfragen laden weder Menschen noch EXIF ungefragt`() = runBlocking {
        val repo = imagesOnly(asset("a1"))
        feed(repo).firstPage(AppSettings(showExif = false, showVideos = false))

        val query = repo.queries.single()
        assertFalse(query.withPeople)
        assertFalse(query.withExif)
        assertTrue(repo.randomQueries.all { !it.withPeople && !it.withExif })

        val withExif = imagesOnly(asset("a1"))
        feed(withExif).firstPage(AppSettings(showExif = true, showVideos = false))
        assertTrue(withExif.queries.single().withExif)
    }

    @Test
    fun `People und Metadaten werden nur bei Bedarf angefordert`() = runBlocking {
        val people = imagesOnly(asset("a1"))
        feed(people).firstPage(AppSettings(showPeople = true, showVideos = false))
        assertTrue(people.queries.single().withPeople)

        listOf(
            AppSettings(showCamera = true),
            AppSettings(showDescription = true),
            AppSettings(minRating = 3),
        ).forEach { settings ->
            val repo = imagesOnly(asset("a1"))
            feed(repo).firstPage(settings.copy(showVideos = false))
            assertTrue("EXIF fehlt für $settings", repo.queries.single().withExif)
        }

        val plain = imagesOnly(asset("a1"))
        feed(plain).firstPage(AppSettings())
        assertFalse(plain.queries.first().withPeople)
        assertFalse(plain.queries.first().withExif)
    }

    @Test
    fun `Memory gewinnt Dedup und behaelt Badge`() = runBlocking {
        val repo = FakeRepo(
            search = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList()
                else listOf(asset("dup"), asset("fav", favorite = true))
            },
            memories = listOf(asset("dup", badge = 4)),
        )
        val settings = AppSettings(
            favoritesOnly = true,
            memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
            memorySharePercent = 100,
        )
        val result = feed(repo).firstPage(settings)

        assertEquals(2, result.size)
        val dup = result.single { it.id == "dup" }
        assertEquals(4, dup.memoryYears)
        assertEquals(MediaSourceKind.MEMORY, dup.source?.kind)
        assertEquals(MediaSourceKind.FAVORITE, result.single { it.id == "fav" }.source?.kind)
    }

    @Test
    fun `Memories werden beigemischt wenn aktiviert`() = runBlocking {
        val pool = (1..100).map { i -> asset("p$i") }
        val memories = (1..3).map { asset("m$it", badge = it) }
        val repo = FakeRepo(
            search = { query -> if (query.mediaKind == MediaKind.VIDEO) emptyList() else pool },
            memories = memories,
        )

        val without = feed(repo).firstPage(AppSettings(memoryTypes = emptySet()))
        assertEquals(100, without.size)
        assertTrue(without.none { it.source?.kind == MediaSourceKind.MEMORY })

        val with = feed(repo).firstPage(
            AppSettings(memoryTypes = setOf(MemoryKind.ON_THIS_DAY)),
        )
        assertEquals(103, with.size)
        assertEquals(3, with.count { it.source?.kind == MediaSourceKind.MEMORY })
        assertTrue(with.take(with.size / 2).any { it.source?.kind == MediaSourceKind.MEMORY })
    }

    @Test
    fun `Memories werden bei Anteil null nicht geladen`() = runBlocking {
        val repo = FakeRepo(
            search = { query -> if (query.mediaKind == MediaKind.VIDEO) emptyList() else listOf(asset("i1")) },
            memories = listOf(asset("m1", badge = 2)),
        )
        val result = feed(repo).firstPage(
            AppSettings(
                memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
                memorySharePercent = 0,
            ),
        )

        assertEquals(0, repo.memoryCalls)
        assertTrue(result.none { it.source?.kind == MediaSourceKind.MEMORY })
    }

    @Test
    fun `Jahresgrenze landet als takenAfter in der Abfrage`() = runBlocking {
        val repo = imagesOnly(asset("a1"))
        feed(repo).firstPage(AppSettings(takenFromYear = 2008, showVideos = false))

        val query = repo.queries.single()
        assertEquals(yearStartIso(2008), query.takenAfter)
        assertNull(query.takenBefore)
    }

    @Test
    fun `Ausschluesse und Mindestbewertung gehen in die Abfrage`() = runBlocking {
        val repo = imagesOnly(asset("a1"))
        feed(repo).firstPage(
            AppSettings(
                showVideos = false,
                excludedAlbumIds = setOf("a1"),
                excludedPersonIds = setOf("p1"),
                excludedTagIds = setOf("t1"),
                minRating = 4,
            ),
        )

        val query = repo.queries.single()
        assertEquals(setOf("a1"), query.excludedAlbumIds)
        assertEquals(setOf("p1"), query.excludedPersonIds)
        assertEquals(setOf("t1"), query.excludedTagIds)
        assertEquals(4, query.minRating)
        assertTrue(query.withExif)
    }

    @Test
    fun `Memories werden nach Mindestbewertung gefiltert`() = runBlocking {
        val repo = FakeRepo(
            search = { query -> if (query.mediaKind == MediaKind.VIDEO) emptyList() else listOf(asset("i1")) },
            memories = listOf(
                asset("unrated", badge = 3),
                asset("low", badge = 4).copy(rating = 2),
                asset("high", badge = 5).copy(rating = 5),
            ),
        )
        val result = feed(repo).firstPage(
            AppSettings(
                showVideos = false,
                memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
                minRating = 4,
            ),
        )

        val memoryIds = result.filter { it.source?.kind == MediaSourceKind.MEMORY }.map { it.id }
        assertEquals(listOf("high"), memoryIds)
    }

    @Test
    fun `Memories vor der Jahresgrenze entfallen`() = runBlocking {
        val repo = FakeRepo(
            search = { query -> if (query.mediaKind == MediaKind.VIDEO) emptyList() else listOf(asset("i1")) },
            memories = listOf(
                asset("old", takenAt = "2004-05-01T10:00:00.000Z", badge = 22),
                asset("new", takenAt = "2009-05-01T10:00:00.000Z", badge = 17),
            ),
        )
        val result = feed(repo).firstPage(
            AppSettings(
                showVideos = false,
                takenFromYear = 2008,
                memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
            ),
        )

        val memoryIds = result.filter { it.source?.kind == MediaSourceKind.MEMORY }.map { it.id }
        assertEquals(listOf("new"), memoryIds)
    }

    @Test
    fun `Memory-Videos folgen dem Video-Schalter`() = runBlocking {
        val repo = FakeRepo(
            search = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else listOf(asset("i1"))
            },
            memories = listOf(
                asset("mv", kind = MediaKind.VIDEO, badge = 2),
                asset("mi", badge = 3),
            ),
        )
        val memories = setOf(MemoryKind.ON_THIS_DAY)

        val off = feed(repo).firstPage(
            AppSettings(showVideos = false, memoryTypes = memories),
        )
        assertTrue(off.none { it.kind == MediaKind.VIDEO })

        val on = feed(repo).firstPage(
            AppSettings(showVideos = true, videoSharePercent = 10, memoryTypes = memories),
        )
        assertTrue(on.any { it.id == "mv" })

        val zeroShare = feed(repo).firstPage(
            AppSettings(showVideos = true, videoSharePercent = 0, memoryTypes = memories),
        )
        assertTrue(zeroShare.none { it.kind == MediaKind.VIDEO })
    }

    @Test
    fun `Standard mischt Zufallsfunde aus der Bibliothek bei`() = runBlocking {
        val repo = FakeRepo(
            search = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else (1..6).map { asset("i$it") }
            },
            random = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else (1..2).map { asset("r$it") }
            },
        )
        val result = feed(repo).firstPage(AppSettings())

        assertEquals(PoolMix.BALANCED, AppSettings().poolMix)
        assertEquals(listOf(MediaKind.IMAGE, MediaKind.VIDEO), repo.queries.map { it.mediaKind })
        assertEquals(listOf(MediaKind.IMAGE, MediaKind.VIDEO), repo.randomQueries.map { it.mediaKind })
        assertEquals(AssetFeed.RECENT_PART.toLong(), repo.queries.first().size)
        assertEquals(AssetFeed.RANDOM_PART.toLong(), repo.randomQueries.first().size)
        assertEquals(8, result.size)
        assertTrue(result.any { it.id == "r1" })
    }

    @Test
    fun `PoolMix RANDOM fragt nur die Zufallsauswahl ab`() = runBlocking {
        val repo = FakeRepo(
            search = { listOf(asset("i1")) },
            random = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else listOf(asset("r1"))
            },
        )
        val result = feed(repo).firstPage(
            AppSettings(poolMix = PoolMix.RANDOM, showVideos = false),
        )

        assertTrue(repo.queries.isEmpty())
        assertEquals(listOf(MediaKind.IMAGE), repo.randomQueries.map { it.mediaKind })
        assertEquals(listOf("r1"), result.map { it.id })
    }

    @Test
    fun `BALANCED bevorzugt den neuesten Treffer bei Duplikaten`() = runBlocking {
        val repo = FakeRepo(
            search = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else listOf(asset("a"), asset("b"))
            },
            random = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else listOf(asset("b"), asset("c"))
            },
        )
        val result = feed(repo).firstPage(
            AppSettings(showVideos = false, memoryTypes = emptySet()),
        )

        assertEquals(3, result.size)
        assertEquals(setOf("a", "b", "c"), result.map { it.id }.toSet())
    }

    @Test
    fun `Seiten folgen dem Cursor und wiederholen keine IDs`() = runBlocking {
        val repo = FakeRepo(
            searchPage = { query ->
                if (query.cursor == null) {
                    AssetPage(listOf(asset("a"), asset("b")), "page-2")
                } else {
                    AssetPage(listOf(asset("b"), asset("c")), null)
                }
            },
            search = { emptyList() },
        )
        val session = feed(repo).session(
            AppSettings(
                poolMix = PoolMix.RECENT,
                showVideos = false,
                memoryTypes = emptySet(),
            ),
        )

        val first = session.nextPage().getOrThrow()
        val second = session.nextPage().getOrThrow()

        assertEquals(setOf("a", "b"), first.assets.map { it.id }.toSet())
        assertTrue(first.hasMore)
        assertEquals(listOf("c"), second.assets.map { it.id })
        assertFalse(second.hasMore)
        assertEquals("page-2", repo.queries[1].cursor)
        assertEquals(AssetFeed.PAGE_SIZE.toLong(), repo.queries.first().size)
    }

    @Test
    fun `Aktuelles markiert Aufnahmen der letzten vier Wochen`() = runBlocking {
        val now = LocalDateTime.of(2026, 12, 4, 12, 0)
        val repo = imagesOnly(
            asset("fresh", "2026-11-20T10:00:00.000Z"),
            asset("edge", "2026-11-06T13:00:00"),
            asset("old", "2026-11-01T10:00:00"),
            asset("none"),
        )
        val result = feed(repo).firstPage(
            AppSettings(showVideos = false, memoryTypes = emptySet()),
            now = now,
        )

        assertEquals(setOf("fresh", "edge"), result.filter { it.isRecent }.map { it.id }.toSet())
    }

    @Test
    fun `Videos werden im festen Abstand eingestreut`() = runBlocking {
        val repo = FakeRepo(search = { query ->
            if (query.mediaKind == MediaKind.VIDEO) {
                (1..2).map { asset("v$it", kind = MediaKind.VIDEO) }
            } else {
                (1..6).map { asset("i$it") }
            }
        })
        val settings = AppSettings(
            showVideos = true,
            videoSharePercent = 50,
            poolMix = PoolMix.RECENT,
        )
        val result = feed(repo).firstPage(settings)

        assertEquals(8, result.size)
        assertEquals(listOf(0, 2), result.indices.filter { result[it].kind == MediaKind.VIDEO })
        assertTrue(result.filter { it.kind == MediaKind.VIDEO }.all { it.source?.kind == MediaSourceKind.VIDEO })

        val only = feed(repo).firstPage(settings.copy(videoSharePercent = 100))
        assertEquals(2, only.size)
        assertTrue(only.all { it.kind == MediaKind.VIDEO })

        val zero = FakeRepo(search = { listOf(asset("i1")) })
        val none = feed(zero).firstPage(settings.copy(videoSharePercent = 0))
        assertEquals(listOf(MediaKind.IMAGE), zero.queries.map { it.mediaKind })
        assertEquals(listOf("i1"), none.map { it.id })
    }
}
