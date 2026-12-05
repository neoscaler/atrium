package app.atrium.feature.settings

import app.atrium.core.model.AppSettings
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.PoolMix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoolSummaryTest {

    @Test
    fun `Standard zeigt Fotos, Videos, Erinnerungen und bevorzugt Neueres`() {
        val summary = AppSettings().poolSummary()

        assertEquals(PoolContent.PHOTOS_AND_VIDEOS, summary.content)
        assertTrue(summary.memories)
        assertTrue(summary.preferRecent)
        assertFalse(summary.videoOnly)
    }

    @Test
    fun `Videos aus ergibt reine Fotos`() {
        val summary = AppSettings(showVideos = false).poolSummary()

        assertEquals(PoolContent.PHOTOS, summary.content)
        assertTrue(summary.memories)
    }

    @Test
    fun `volle Videoquote blendet Erinnerungen aus`() {
        val summary = AppSettings(videoSharePercent = 100).poolSummary()

        assertEquals(PoolContent.VIDEOS_ONLY, summary.content)
        assertTrue(summary.videoOnly)
        assertFalse(summary.memories)
    }

    @Test
    fun `ausgeschaltete Erinnerungen landen in der Zusammenfassung`() {
        val summary = AppSettings(memoryTypes = emptySet()).poolSummary()

        assertFalse(summary.memories)
        assertEquals(PoolContent.PHOTOS_AND_VIDEOS, summary.content)
    }

    @Test
    fun `nur Geburtstage gelten als aktive Erinnerungen`() {
        val summary = AppSettings(memoryTypes = setOf(MemoryKind.BIRTHDAY)).poolSummary()

        assertTrue(summary.memories)
    }

    @Test
    fun `Zufallsmodus gilt nicht als neueres zuerst`() {
        val summary = AppSettings(poolMix = PoolMix.RANDOM).poolSummary()

        assertFalse(summary.preferRecent)
    }
}
