package app.atrium.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExclusionsTest {

    @Test
    fun `Ausschluss toggles fuegen hinzu und entfernen wieder`() {
        val album = AppSettings().copy(excludedAlbumIds = setOf("a1"))
        val person = album.copy(excludedPersonIds = setOf("p1"))
        val tag = person.copy(excludedTagIds = setOf("t1"))

        assertEquals(setOf("a1"), tag.excludedAlbumIds)
        assertEquals(setOf("p1"), tag.excludedPersonIds)
        assertEquals(setOf("t1"), tag.excludedTagIds)

        val cleared = tag.copy(excludedAlbumIds = emptySet())
        assertTrue(cleared.excludedAlbumIds.isEmpty())
    }

    @Test
    fun `Ausschluesse aendern keine gewaehlte Quelle`() {
        val settings = AppSettings(albumIds = setOf("a1"), personIds = setOf("p1"))
        val withExclusion = settings.copy(excludedAlbumIds = setOf("a1"))

        assertEquals(setOf("a1"), withExclusion.albumIds)
        assertEquals(setOf("p1"), withExclusion.personIds)
    }

    @Test
    fun `resetExclusions leert Jahr Bewertung und alle Gruppen`() {
        val settings = AppSettings(
            takenFromYear = 2008,
            minRating = 4,
            excludedAlbumIds = setOf("a1"),
            excludedPersonIds = setOf("p1"),
            excludedTagIds = setOf("t1"),
            albumIds = setOf("a2"),
            showVideos = false,
        )

        val reset = settings.resetExclusions()

        assertNull(reset.takenFromYear)
        assertNull(reset.minRating)
        assertTrue(reset.excludedAlbumIds.isEmpty())
        assertTrue(reset.excludedPersonIds.isEmpty())
        assertTrue(reset.excludedTagIds.isEmpty())
        assertEquals(setOf("a2"), reset.albumIds)
        assertFalse(reset.showVideos)
    }

    @Test
    fun `resetMix laesst Ausschluesse und Quellen stehen`() {
        val settings = AppSettings(
            poolMix = PoolMix.RANDOM,
            showVideos = false,
            videoSharePercent = 40,
            memoryTypes = emptySet(),
            memorySharePercent = 25,
            excludedAlbumIds = setOf("a1"),
            minRating = 3,
            albumIds = setOf("a2"),
        )

        val reset = settings.resetMix()

        assertEquals(PoolMix.BALANCED, reset.poolMix)
        assertTrue(reset.showVideos)
        assertEquals(5, reset.videoSharePercent)
        assertEquals(setOf(MemoryKind.ON_THIS_DAY), reset.memoryTypes)
        assertEquals(10, reset.memorySharePercent)
        assertEquals(setOf("a1"), reset.excludedAlbumIds)
        assertEquals(3, reset.minRating)
        assertEquals(setOf("a2"), reset.albumIds)
    }

    @Test
    fun `sourceFullyExcluded erkennt volle Ueberdeckung`() {
        assertTrue(AppSettings(albumIds = setOf("a1"), excludedAlbumIds = setOf("a1")).sourceFullyExcluded())
        assertTrue(
            AppSettings(albumIds = setOf("a1", "a2"), excludedAlbumIds = setOf("a1", "a2"))
                .sourceFullyExcluded(),
        )
        assertTrue(AppSettings(personIds = setOf("p1"), excludedPersonIds = setOf("p1")).sourceFullyExcluded())
        assertTrue(AppSettings(tagIds = setOf("t1"), excludedTagIds = setOf("t1")).sourceFullyExcluded())
    }

    @Test
    fun `sourceFullyExcluded bleibt bei Teilueberdeckung oder Bibliothek falsch`() {
        assertFalse(
            AppSettings(albumIds = setOf("a1", "a2"), excludedAlbumIds = setOf("a1"))
                .sourceFullyExcluded(),
        )
        assertFalse(AppSettings().sourceFullyExcluded())
        assertFalse(AppSettings(favoritesOnly = true, excludedAlbumIds = setOf("a1")).sourceFullyExcluded())
    }

    @Test
    fun `MediaExclusions kennt aktiv und Zaehler`() {
        assertFalse(MediaExclusions().isActive)
        assertEquals(0, MediaExclusions().entryCount)

        val full = MediaExclusions(
            albumIds = setOf("a1"),
            personIds = setOf("p1", "p2"),
            tagIds = setOf("t1"),
            beforeYear = 2010,
            minRating = 4,
        )
        assertTrue(full.isActive)
        assertEquals(4, full.entryCount)

        assertTrue(MediaExclusions(beforeYear = 2000).isActive)
        assertTrue(MediaExclusions(minRating = 1).isActive)
    }

    @Test
    fun `filter wird zur gleichnamigen Abfrage`() {
        val settings = AppSettings(
            albumIds = setOf("a1"),
            favoritesOnly = false,
            takenFromYear = 2008,
            excludedAlbumIds = setOf("a2"),
            excludedPersonIds = setOf("p1"),
            excludedTagIds = setOf("t1"),
            minRating = 4,
        )

        val query = settings.filter.toAssetQuery()

        assertEquals(listOf("a1"), query.albumIds)
        assertEquals(setOf("a2"), query.excludedAlbumIds)
        assertEquals(setOf("p1"), query.excludedPersonIds)
        assertEquals(setOf("t1"), query.excludedTagIds)
        assertEquals(4, query.minRating)
        assertEquals(yearStartIso(2008), query.takenAfter)
        assertNull(query.mediaKind)
        assertNull(query.isFavorite)
    }

    @Test
    fun `filter traegt Ausschluesse und Bewertung`() {
        val settings = AppSettings(
            excludedAlbumIds = setOf("a1"),
            excludedPersonIds = setOf("p1"),
            excludedTagIds = setOf("t1"),
            minRating = 3,
        )

        val filter = settings.filter

        assertEquals(setOf("a1"), filter.excludedAlbumIds)
        assertEquals(setOf("p1"), filter.excludedPersonIds)
        assertEquals(setOf("t1"), filter.excludedTagIds)
        assertEquals(3, filter.minRating)
        assertTrue(filter.isActive)
    }
}
