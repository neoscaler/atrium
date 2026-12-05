package app.atrium.data.immich

import app.atrium.core.model.AssetQuery
import app.atrium.data.immich.api.model.IdsFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchFilterMappingTest {

    @Test
    fun `ohne Auswahl und Ausschluesse bleiben die ID-Filter leer`() {
        val filter = AssetQuery().toSearchFilter()

        assertNull(filter.albumIds)
        assertNull(filter.personIds)
        assertNull(filter.tagIds)
        assertNull(filter.rating)
    }

    @Test
    fun `Ausschluesse landen als none in allen drei Gruppen`() {
        val filter = AssetQuery(
            excludedAlbumIds = setOf("a1", "a2"),
            excludedPersonIds = setOf("p1"),
            excludedTagIds = setOf("t1"),
        ).toSearchFilter()

        assertEquals(IdsFilter(none = listOf("a1", "a2")), filter.albumIds)
        assertEquals(IdsFilter(none = listOf("p1")), filter.personIds)
        assertEquals(IdsFilter(none = listOf("t1")), filter.tagIds)
    }

    @Test
    fun `gewaehlte Quelle und Ausschluss duerfen zusammen greifen`() {
        val filter = AssetQuery(
            albumIds = listOf("a1", "a2"),
            excludedAlbumIds = setOf("a9"),
        ).toSearchFilter()

        assertEquals(IdsFilter(any = listOf("a1", "a2"), none = listOf("a9")), filter.albumIds)
    }

    @Test
    fun `Mindestbewertung wird zur gte-Filterung`() {
        val filter = AssetQuery(minRating = 4).toSearchFilter()

        assertEquals(4.0, filter.rating?.gte!!, 0.0001)
        assertNull(filter.rating?.lt)
    }

    @Test
    fun `leere Ausschlussmengen erzeugen keinen Filter`() {
        val filter = AssetQuery(
            albumIds = emptyList(),
            excludedAlbumIds = emptySet(),
        ).toSearchFilter()

        assertNull(filter.albumIds)
    }
}
