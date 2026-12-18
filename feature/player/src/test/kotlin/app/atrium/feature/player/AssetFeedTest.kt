package app.atrium.feature.player

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.Album
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetOrdering
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.FaceBox
import app.atrium.core.model.LibraryStats
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaFilter
import app.atrium.core.model.MediaKind
import app.atrium.core.model.MediaSourceKind
import app.atrium.core.model.MemoryCadence
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.Person
import app.atrium.core.model.PhotoInfo
import app.atrium.core.model.PoolMix
import app.atrium.core.model.Tag
import app.atrium.core.model.VideoMix
import app.atrium.core.model.yearStartIso
import app.atrium.domain.ImmichRepository
import app.atrium.domain.ShowHistoryRepository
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

    private class FakeHistory(initial: Set<String> = emptySet()) : ShowHistoryRepository {
        val ids = LinkedHashSet(initial)
        val recorded = mutableListOf<String>()

        override suspend fun recentAssets(): Set<String> = ids.toSet()

        override suspend fun recordShown(assetIds: Collection<String>) {
            recorded += assetIds
            assetIds.forEach { id ->
                ids.remove(id)
                ids.add(id)
            }
        }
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

    private fun feed(
        repo: ImmichRepository,
        history: FakeHistory = FakeHistory(),
    ) = AssetFeed(repo, AppDispatchers(), history)

    private suspend fun AssetFeed.firstPage(
        settings: AppSettings,
        random: Random = Random(1),
        now: LocalDateTime = LocalDateTime.now(),
    ): List<MediaAsset> = session(settings, random, now).nextPage().getOrThrow().assets

    private fun imagesOnly(vararg assets: MediaAsset) = FakeRepo(
        search = { query -> if (query.mediaKind == MediaKind.VIDEO) emptyList() else assets.toList() },
    )

    private fun quietVideos() = AppSettings(videoMix = VideoMix.OFF)

    @Test
    fun `ohne Filter wird die ganze Bibliothek abgefragt`() = runBlocking {
        val repo = imagesOnly(asset("a1"))
        val result = feed(repo).firstPage(
            AppSettings(poolMix = PoolMix.RECENT, memoryTypes = emptySet()),
        )

        assertEquals(listOf(MediaKind.IMAGE), repo.queries.map { it.mediaKind })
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
            videoMix = VideoMix.OFF,
            memoryTypes = emptySet(),
            poolMix = PoolMix.RECENT,
        )
        feed(repo).firstPage(settings)

        val query = repo.queries.single()
        assertEquals(listOf("al1", "al2"), query.albumIds)
        assertEquals(listOf("p1"), query.personIds)
        assertEquals(listOf("t1"), query.tagIds)
        assertEquals(true, query.isFavorite)
        assertEquals(MediaKind.IMAGE, query.mediaKind)
        assertEquals(AssetFeed.RECENT_BUFFER_SIZE.toLong(), query.size)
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

        val album = feed(repo).firstPage(
            AppSettings(albumIds = setOf("al1"), memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
        )
        val person = feed(repo).firstPage(
            AppSettings(personIds = setOf("p1"), memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
        )
        val tag = feed(repo).firstPage(
            AppSettings(tagIds = setOf("t1"), memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
        )

        assertEquals(MediaSourceKind.ALBUM, album.single().source?.kind)
        assertEquals("Trips", album.single().source?.label)
        assertEquals(MediaSourceKind.PERSON, person.single().source?.kind)
        assertEquals("Ada", person.single().source?.label)
        assertEquals(MediaSourceKind.TAG, tag.single().source?.kind)
        assertEquals("Sunset", tag.single().source?.label)

        val many = feed(repo).firstPage(
            AppSettings(albumIds = setOf("al1", "al2"), memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
        )
        assertEquals(MediaSourceKind.ALBUM, many.single().source?.kind)
        assertNull(many.single().source?.label)
    }

    @Test
    fun `Favoriten-Filter setzt Favorite-Badge`() = runBlocking {
        val repo = imagesOnly(asset("a1", favorite = true))
        val result = feed(repo).firstPage(
            AppSettings(favoritesOnly = true, memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
        )

        assertEquals(MediaSourceKind.FAVORITE, result.single().source?.kind)
        assertEquals(true, repo.queries.first().isFavorite)
    }

    @Test
    fun `Videoabfragen folgen dem Mix-Modus`() = runBlocking {
        val off = FakeRepo(search = { listOf(asset("i1")) })
        feed(off).firstPage(
            AppSettings(videoMix = VideoMix.OFF, memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
        )
        assertEquals(listOf(MediaKind.IMAGE), off.queries.map { it.mediaKind })

        val on = FakeRepo(
            search = { query ->
                if (query.mediaKind == MediaKind.VIDEO) (1..20).map { asset("v$it", kind = MediaKind.VIDEO) }
                else (1..10).map { asset("i$it") }
            },
        )
        feed(on).firstPage(
            AppSettings(videoMix = VideoMix.ONE_IN_10, memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
        )
        assertEquals(listOf(MediaKind.IMAGE, MediaKind.VIDEO), on.queries.map { it.mediaKind })

        val only = FakeRepo(search = { listOf(asset("v1", kind = MediaKind.VIDEO)) })
        feed(only).firstPage(AppSettings(videoMix = VideoMix.ONLY, poolMix = PoolMix.RECENT))
        assertEquals(listOf(MediaKind.VIDEO), only.queries.map { it.mediaKind })
    }

    @Test
    fun `Poolabfragen laden weder Menschen noch EXIF ungefragt`() = runBlocking {
        val repo = imagesOnly(asset("a1"))
        feed(repo).firstPage(
            AppSettings(photoInfo = PhotoInfo.OFF, videoMix = VideoMix.OFF, poolMix = PoolMix.RECENT),
        )

        val query = repo.queries.single()
        assertFalse(query.withPeople)
        assertFalse(query.withExif)
        assertTrue(repo.randomQueries.all { !it.withPeople && !it.withExif })

        val withExif = imagesOnly(asset("a1"))
        feed(withExif).firstPage(
            AppSettings(photoInfo = PhotoInfo.MINIMAL, videoMix = VideoMix.OFF, poolMix = PoolMix.RECENT),
        )
        assertTrue(withExif.queries.single().withExif)
    }

    @Test
    fun `People und Metadaten werden nur bei Bedarf angefordert`() = runBlocking {
        val people = imagesOnly(asset("a1"))
        feed(people).firstPage(
            AppSettings(
                photoInfo = PhotoInfo(placeDate = true, people = true, camera = true, description = true),
                videoMix = VideoMix.OFF,
                poolMix = PoolMix.RECENT,
            ),
        )
        assertTrue(people.queries.single().withPeople)

        val minRating = imagesOnly(asset("a1"))
        feed(minRating).firstPage(
            AppSettings(minRating = 3, videoMix = VideoMix.OFF, memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
        )
        assertTrue(minRating.queries.single().withExif)

        val plain = imagesOnly(asset("a1"))
        feed(plain).firstPage(
            AppSettings(videoMix = VideoMix.OFF, memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
        )
        assertFalse(plain.queries.first().withPeople)
        assertFalse(plain.queries.first().withExif)
    }

    @Test
    fun `Memory gewinnt Dedup und behaelt Badge`() = runBlocking {
        val repo = FakeRepo(
            search = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList()
                else (1..6).map { asset(if (it == 1) "dup" else "i$it", favorite = it == 2) }
            },
            memories = listOf(asset("dup", badge = 4)),
        )
        val result = feed(repo).firstPage(
            AppSettings(
                videoMix = VideoMix.OFF,
                memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
                poolMix = PoolMix.RECENT,
            ),
        )

        val dup = result.single { it.id == "dup" }
        assertEquals(4, dup.memoryYears)
        assertEquals(MediaSourceKind.MEMORY, dup.source?.kind)
        assertEquals(1, result.count { it.id == "dup" })
    }

    @Test
    fun `Memories erscheinen als zusammenhaengender Block`() = runBlocking {
        val pool = (1..60).map { i -> asset("p$i") }
        val memories = (1..9).map { asset("m$it", badge = it) }
        val repo = FakeRepo(
            search = { query -> if (query.mediaKind == MediaKind.VIDEO) emptyList() else pool },
            memories = memories,
        )

        val without = feed(repo).firstPage(
            AppSettings(memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
        )
        assertEquals(60, without.size)
        assertTrue(without.none { it.source?.kind == MediaSourceKind.MEMORY })

        val with = feed(repo).firstPage(
            AppSettings(
                videoMix = VideoMix.OFF,
                memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
                memoryCadence = MemoryCadence.EVERY_30,
                displayIntervalSeconds = 60,
                poolMix = PoolMix.RECENT,
            ),
        )
        assertEquals(66, with.size)
        val runs = with.indices
            .filter { with[it].source?.kind == MediaSourceKind.MEMORY }
            .groupByConsecutive()
        assertEquals(listOf(3, 3), runs)
        assertEquals(1, repo.memoryCalls)
    }

    @Test
    fun `Memories werden bei ausgeschalteter Kadenz nicht geladen`() = runBlocking {
        val repo = FakeRepo(
            search = { query -> if (query.mediaKind == MediaKind.VIDEO) emptyList() else listOf(asset("i1")) },
            memories = listOf(asset("m1", badge = 2)),
        )
        val result = feed(repo).firstPage(
            AppSettings(
                memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
                memoryCadence = MemoryCadence.OFF,
                poolMix = PoolMix.RECENT,
            ),
        )

        assertEquals(0, repo.memoryCalls)
        assertTrue(result.none { it.source?.kind == MediaSourceKind.MEMORY })
    }

    @Test
    fun `Jahresgrenze landet als takenAfter in der Abfrage`() = runBlocking {
        val repo = imagesOnly(asset("a1"))
        feed(repo).firstPage(
            quietVideos().copy(takenFromYear = 2008, memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
        )

        val query = repo.queries.single()
        assertEquals(yearStartIso(2008), query.takenAfter)
        assertNull(query.takenBefore)
    }

    @Test
    fun `Ausschluesse und Mindestbewertung gehen in die Abfrage`() = runBlocking {
        val repo = imagesOnly(asset("a1"))
        feed(repo).firstPage(
            quietVideos().copy(
                memoryTypes = emptySet(),
                excludedAlbumIds = setOf("a1"),
                excludedPersonIds = setOf("p1"),
                excludedTagIds = setOf("t1"),
                minRating = 4,
                poolMix = PoolMix.RECENT,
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
            search = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else (1..2).map { asset("i$it") }
            },
            memories = listOf(
                asset("unrated", badge = 3),
                asset("low", badge = 4).copy(rating = 2),
                asset("high", badge = 5).copy(rating = 5),
            ),
        )
        val result = feed(repo).firstPage(
            quietVideos().copy(
                memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
                minRating = 4,
                poolMix = PoolMix.RECENT,
            ),
        )

        val memoryIds = result.filter { it.source?.kind == MediaSourceKind.MEMORY }.map { it.id }
        assertEquals(listOf("high"), memoryIds)
    }

    @Test
    fun `Memories vor der Jahresgrenze entfallen`() = runBlocking {
        val repo = FakeRepo(
            search = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else (1..2).map { asset("i$it") }
            },
            memories = listOf(
                asset("old", takenAt = "2004-05-01T10:00:00.000Z", badge = 22),
                asset("new", takenAt = "2009-05-01T10:00:00.000Z", badge = 17),
            ),
        )
        val result = feed(repo).firstPage(
            quietVideos().copy(
                takenFromYear = 2008,
                memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
                poolMix = PoolMix.RECENT,
            ),
        )

        val memoryIds = result.filter { it.source?.kind == MediaSourceKind.MEMORY }.map { it.id }
        assertEquals(listOf("new"), memoryIds)
    }

    @Test
    fun `Memory-Videos folgen dem Video-Schalter`() = runBlocking {
        val repo = FakeRepo(
            search = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else (1..2).map { asset("i$it") }
            },
            memories = listOf(
                asset("mv", kind = MediaKind.VIDEO, badge = 2),
                asset("mi", badge = 3),
            ),
        )
        val memories = setOf(MemoryKind.ON_THIS_DAY)

        val off = feed(repo).firstPage(
            AppSettings(videoMix = VideoMix.OFF, memoryTypes = memories, poolMix = PoolMix.RECENT),
        )
        assertTrue(off.none { it.kind == MediaKind.VIDEO })

        val on = feed(repo).firstPage(
            AppSettings(videoMix = VideoMix.ONE_IN_10, memoryTypes = memories, poolMix = PoolMix.RECENT),
        )
        assertTrue(on.any { it.id == "mv" })
    }

    @Test
    fun `Standard zieht Zufallsfunde aus der Bibliothek`() = runBlocking {
        val repo = FakeRepo(
            search = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else (1..6).map { asset("i$it") }
            },
            random = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else (1..2).map { asset("r$it") }
            },
        )
        val result = feed(repo).firstPage(AppSettings(memoryTypes = emptySet()))

        assertEquals(PoolMix.RANDOM, AppSettings().poolMix)
        assertTrue(repo.queries.isEmpty())
        assertEquals(listOf(MediaKind.IMAGE), repo.randomQueries.map { it.mediaKind })
        assertEquals(AssetFeed.RANDOM_BATCH_SIZE.toLong(), repo.randomQueries.first().size)
        assertEquals(2, result.size)
        assertTrue(result.any { it.id == "r1" })
    }

    @Test
    fun `BALANCED mischt Zufallsfunde aus der Bibliothek bei`() = runBlocking {
        val repo = FakeRepo(
            search = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else (1..6).map { asset("i$it") }
            },
            random = { query ->
                if (query.mediaKind == MediaKind.VIDEO) emptyList() else (1..2).map { asset("r$it") }
            },
        )
        val result = feed(repo).firstPage(
            AppSettings(memoryTypes = emptySet(), poolMix = PoolMix.BALANCED),
        )

        assertEquals(listOf(MediaKind.IMAGE), repo.queries.map { it.mediaKind })
        assertEquals(listOf(MediaKind.IMAGE), repo.randomQueries.map { it.mediaKind })
        assertEquals(AssetFeed.RECENT_BUFFER_SIZE.toLong(), repo.queries.first().size)
        assertEquals(AssetFeed.RANDOM_BATCH_SIZE.toLong(), repo.randomQueries.first().size)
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
            quietVideos().copy(memoryTypes = emptySet()),
        )

        assertTrue(repo.queries.isEmpty())
        assertEquals(listOf(MediaKind.IMAGE), repo.randomQueries.map { it.mediaKind })
        assertEquals(AssetFeed.RANDOM_BATCH_SIZE.toLong(), repo.randomQueries.first().size)
        assertEquals(listOf("r1"), result.map { it.id })
    }

    @Test
    fun `Random-Batch deckt mehrere Seiten und ueberspringt Historie`() = runBlocking {
        val assets = (1..302).map { asset("r$it") }
        val repo = FakeRepo(random = { query ->
            if (query.mediaKind == MediaKind.VIDEO) emptyList() else assets
        })
        val history = FakeHistory(setOf("r1", "r2"))
        val session = feed(repo, history).session(
            quietVideos().copy(memoryTypes = emptySet()),
        )

        val pages = (1..3).map { session.nextPage().getOrThrow().assets }
        val shown = pages.flatten().map { it.id }

        assertEquals(300, shown.size)
        assertEquals(300, shown.toSet().size)
        assertFalse(shown.contains("r1"))
        assertFalse(shown.contains("r2"))
        assertEquals(1, repo.randomQueries.size)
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
            quietVideos().copy(memoryTypes = emptySet(), poolMix = PoolMix.BALANCED),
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
            quietVideos().copy(
                poolMix = PoolMix.RECENT,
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
        assertEquals(AssetFeed.RECENT_BUFFER_SIZE.toLong(), repo.queries.first().size)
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
            quietVideos().copy(memoryTypes = emptySet(), poolMix = PoolMix.RECENT),
            now = now,
        )

        assertEquals(setOf("fresh", "edge"), result.filter { it.isRecent }.map { it.id }.toSet())
    }

    @Test
    fun `Videos werden nach Anteil dosiert und nie benachbart`() = runBlocking {
        val repo = FakeRepo(search = { query ->
            if (query.mediaKind == MediaKind.VIDEO) {
                (1..100).map { asset("v$it", kind = MediaKind.VIDEO) }
            } else {
                (1..40).map { asset("i$it") }
            }
        })
        val result = feed(repo).firstPage(
            AppSettings(
                videoMix = VideoMix.ONE_IN_4,
                poolMix = PoolMix.RECENT,
                memoryTypes = emptySet(),
            ),
        )

        assertEquals(53, result.size)
        val videoIndices = result.indices.filter { result[it].kind == MediaKind.VIDEO }
        assertEquals(13, videoIndices.size)
        assertTrue(videoIndices.zipWithNext().none { (a, b) -> b - a == 1 })
        assertTrue(result.filter { it.kind == MediaKind.VIDEO }.all { it.source?.kind == MediaSourceKind.VIDEO })
    }

    @Test
    fun `seltene Videos bleiben ueber Seitengrenzen hinweg selten`() = runBlocking {
        var page = 0
        val repo = FakeRepo(
            searchPage = { query ->
                if (query.mediaKind == MediaKind.VIDEO) {
                    AssetPage((1..100).map { asset("v$it", kind = MediaKind.VIDEO) }, null)
                } else {
                    val index = page++
                    AssetPage(
                        (1..100).map { asset("p${index}_$it") },
                        if (index < 2) "c${index + 1}" else null,
                    )
                }
            },
        )
        val session = feed(repo).session(
            AppSettings(
                videoMix = VideoMix.ONE_IN_100,
                poolMix = PoolMix.RECENT,
                memoryTypes = emptySet(),
            ),
        )

        val pages = (1..3).map { session.nextPage().getOrThrow().assets }
        assertEquals(3, pages.sumOf { page -> page.count { it.kind == MediaKind.VIDEO } })
    }

    @Test
    fun `Nur Videos liefert ausschliesslich Videos`() = runBlocking {
        val repo = FakeRepo(search = { query ->
            if (query.mediaKind == MediaKind.VIDEO) {
                (1..3).map { asset("v$it", kind = MediaKind.VIDEO) }
            } else {
                (1..5).map { asset("i$it") }
            }
        })
        val only = feed(repo).firstPage(
            AppSettings(
                videoMix = VideoMix.ONLY,
                memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
                poolMix = PoolMix.RECENT,
            ),
        )

        assertEquals(3, only.size)
        assertTrue(only.all { it.kind == MediaKind.VIDEO })
        assertEquals(listOf(MediaKind.VIDEO), repo.queries.map { it.mediaKind })
    }

    @Test
    fun `Historie ueberspringt zuletzt gezeigte Fotos`() = runBlocking {
        val repo = FakeRepo(search = { (1..6).map { asset("p$it") } })
        val history = FakeHistory(setOf("p1", "p2", "p3"))
        val result = feed(repo, history).firstPage(
            quietVideos().copy(poolMix = PoolMix.RECENT, memoryTypes = emptySet()),
        )

        assertEquals(setOf("p4", "p5", "p6"), result.map { it.id }.toSet())
    }

    @Test
    fun `Gezeigte Fotos landen in der Historie`() = runBlocking {
        val repo = FakeRepo(search = { listOf(asset("p1"), asset("p2")) })
        val history = FakeHistory()
        feed(repo, history).firstPage(
            quietVideos().copy(poolMix = PoolMix.RECENT, memoryTypes = emptySet()),
        )

        assertEquals(setOf("p1", "p2"), history.recorded.toSet())
    }

    @Test
    fun `Deckt die Historie den Pool, startet die Sitzung ohne Historie`() = runBlocking {
        val repo = FakeRepo(search = { listOf(asset("p1"), asset("p2"), asset("p3")) })
        val history = FakeHistory(setOf("p1", "p2", "p3"))
        val result = feed(repo, history).firstPage(
            quietVideos().copy(poolMix = PoolMix.RECENT, memoryTypes = emptySet()),
        )

        assertEquals(setOf("p1", "p2", "p3"), result.map { it.id }.toSet())
    }

    @Test
    fun `Deckt die Historie den Random-Pool, startet die Sitzung ohne Historie`() = runBlocking {
        val repo = FakeRepo(random = { query ->
            if (query.mediaKind == MediaKind.VIDEO) emptyList() else listOf(asset("r1"), asset("r2"))
        })
        val history = FakeHistory(setOf("r1", "r2"))
        val result = feed(repo, history).firstPage(
            quietVideos().copy(memoryTypes = emptySet()),
        )

        assertEquals(setOf("r1", "r2"), result.map { it.id }.toSet())
    }

    @Test
    fun `Random-Wiederholungen beenden die Sitzung`() = runBlocking {
        val repo = FakeRepo(
            search = { listOf(asset("i1")) },
            random = { listOf(asset("i1"), asset("i2")) },
        )
        val session = feed(repo).session(
            quietVideos().copy(memoryTypes = emptySet(), poolMix = PoolMix.RANDOM),
        )

        val first = session.nextPage().getOrThrow()
        val second = session.nextPage().getOrThrow()

        assertEquals(setOf("i1", "i2"), first.assets.map { it.id }.toSet())
        assertFalse(second.hasMore)
        assertTrue(second.assets.isEmpty())
    }

    @Test
    fun `Neue Fotos werden ueber die Seiten gestreut`() = runBlocking {
        val all = (1..300).map { asset(if (it <= 100) "new$it" else "old$it") }
        val repo = FakeRepo(search = { all })
        val result = feed(repo).firstPage(
            quietVideos().copy(memoryTypes = emptySet(), poolMix = PoolMix.BALANCED),
        )

        assertEquals(AssetFeed.RECENT_PART, result.size)
        assertTrue(result.any { it.id.startsWith("old") })
    }

    private fun List<Int>.groupByConsecutive(): List<Int> {
        if (isEmpty()) return emptyList()
        val runs = mutableListOf<Int>()
        var size = 1
        for (i in 1 until this.size) {
            if (this[i] == this[i - 1] + 1) size++ else {
                runs += size
                size = 1
            }
        }
        runs += size
        return runs
    }

    @Test
    fun `Album-Session spielt alles in Geschichte-Reihenfolge`() = runBlocking {
        val chronological = listOf(
            asset("old", takenAt = "2020-01-01T10:00:00.000Z"),
            asset("mid", takenAt = "2022-05-05T10:00:00.000Z"),
            asset("new", takenAt = "2024-09-09T10:00:00.000Z", kind = MediaKind.VIDEO),
        )
        val repo = FakeRepo(search = { chronological })
        val album = Album("al1", "Trips", 3)

        val page = feed(repo).albumSession(album, quietVideos()).nextPage().getOrThrow()

        val query = repo.queries.single()
        assertEquals(listOf("al1"), query.albumIds)
        assertEquals(AssetOrdering.OLDEST_FIRST, query.order)
        assertNull(query.mediaKind)
        assertTrue(repo.randomQueries.isEmpty())
        assertEquals(0, repo.memoryCalls)
        assertEquals(listOf("old", "mid", "new"), page.assets.map { it.id })
        assertTrue(page.assets.all { it.source?.kind == MediaSourceKind.ALBUM })
        assertTrue(page.assets.all { it.source?.label == "Trips" })
    }

    @Test
    fun `Album-Session folgt dem Cursor und ignoriert die Historie`() = runBlocking {
        val repo = FakeRepo(
            searchPage = { query ->
                when (query.cursor) {
                    null -> AssetPage(listOf(asset("a1"), asset("a2")), "next")
                    else -> AssetPage(listOf(asset("a3")), null)
                }
            },
        )
        val history = FakeHistory(setOf("a1", "a2", "a3"))
        val session = feed(repo, history).albumSession(Album("al1", "Trips", 3), quietVideos())

        val first = session.nextPage().getOrThrow()
        val second = session.nextPage().getOrThrow()

        assertEquals(listOf("a1", "a2"), first.assets.map { it.id })
        assertTrue(first.hasMore)
        assertEquals(listOf("a3"), second.assets.map { it.id })
        assertFalse(second.hasMore)
        assertNull(repo.queries[0].cursor)
        assertEquals("next", repo.queries[1].cursor)
        assertTrue(history.recorded.isEmpty())
    }
}
