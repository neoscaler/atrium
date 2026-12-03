package app.atrium.feature.player

import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerPagesTest {

    private fun asset(id: String, width: Int, height: Int, kind: MediaKind = MediaKind.IMAGE) = MediaAsset(
        id = id,
        kind = kind,
        width = width,
        height = height,
        takenAt = null,
        isFavorite = false,
        city = null,
        country = null,
        latitude = null,
        longitude = null,
        thumbnailUrl = "file:///$id",
        originalUrl = "file:///$id",
        videoUrl = null,
    )

    private fun portrait(id: String) = asset(id, 900, 1600)
    private fun landscape(id: String) = asset(id, 1600, 900)

    @Test
    fun `portrait screen shows every asset on its own page`() {
        val pages = PlayerPages.build(listOf(portrait("a"), portrait("b"), landscape("c")), pairPortraits = false)
        assertEquals(listOf(listOf("a"), listOf("b"), listOf("c")), pages.map { it.assets.map(MediaAsset::id) })
    }

    @Test
    fun `landscape pairs adjacent portraits`() {
        val pages = PlayerPages.build(listOf(portrait("a"), portrait("b")), pairPortraits = true)
        assertEquals(1, pages.size)
        assertEquals("a", pages[0].first.id)
        assertEquals("b", pages[0].second?.id)
    }

    @Test
    fun `landscape never pairs a landscape photo`() {
        val pages = PlayerPages.build(
            listOf(portrait("a"), landscape("b"), portrait("c")),
            pairPortraits = true,
        )
        assertEquals(listOf(listOf("a", "c"), listOf("b")), pages.map { it.assets.map(MediaAsset::id) })
    }

    @Test
    fun `landscape skips videos and keeps them as own pages`() {
        val pages = PlayerPages.build(
            listOf(portrait("a"), asset("v", 900, 1600, MediaKind.VIDEO), portrait("c")),
            pairPortraits = true,
        )
        assertEquals(listOf(listOf("a", "c"), listOf("v")), pages.map { it.assets.map(MediaAsset::id) })
    }

    @Test
    fun `every asset appears exactly once`() {
        val assets = listOf(
            portrait("a"),
            landscape("b"),
            portrait("c"),
            portrait("d"),
            landscape("e"),
            portrait("f"),
        )
        val pages = PlayerPages.build(assets, pairPortraits = true)
        val ids = pages.flatMap { it.assets }.map(MediaAsset::id)
        assertEquals(assets.size, ids.size)
        assertEquals(assets.map(MediaAsset::id).toSet(), ids.toSet())
        assertTrue(pages.all { it.second == null || (it.first.isPortrait && it.second.isPortrait) })
    }

    @Test
    fun `a lone portrait stays a single page`() {
        val pages = PlayerPages.build(listOf(landscape("a"), portrait("b"), landscape("c")), pairPortraits = true)
        assertEquals(listOf(listOf("a"), listOf("b"), listOf("c")), pages.map { it.assets.map(MediaAsset::id) })
    }
}
