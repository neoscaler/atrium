package app.atrium.feature.settings

import app.atrium.core.model.AppSettings
import app.atrium.core.model.MemoryCadence
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.PoolMix
import app.atrium.core.model.VideoMix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoolSummaryTest {

    @Test
    fun `Standard zeigt Fotos, seltene Videos, stuendliche Memories und bevorzugt Neueres`() {
        val summary = AppSettings().poolSummary()

        assertEquals(PoolContent.PHOTOS_AND_VIDEOS, summary.content)
        assertEquals(VideoMix.ONE_IN_50, summary.videos)
        assertEquals(MemoryCadence.EVERY_60, summary.memories)
        assertTrue(summary.preferRecent)
        assertFalse(summary.videoOnly)
    }

    @Test
    fun `Videos aus ergibt reine Fotos`() {
        val summary = AppSettings(videoMix = VideoMix.OFF).poolSummary()

        assertEquals(PoolContent.PHOTOS, summary.content)
        assertEquals(MemoryCadence.EVERY_60, summary.memories)
    }

    @Test
    fun `nur Videos blendet Erinnerungen aus`() {
        val summary = AppSettings(videoMix = VideoMix.ONLY).poolSummary()

        assertEquals(PoolContent.VIDEOS_ONLY, summary.content)
        assertTrue(summary.videoOnly)
        assertEquals(MemoryCadence.OFF, summary.memories)
    }

    @Test
    fun `ausgeschaltete Erinnerungen landen nicht in der Zusammenfassung`() {
        val noTypes = AppSettings(memoryTypes = emptySet()).poolSummary()
        assertEquals(MemoryCadence.OFF, noTypes.memories)

        val noCadence = AppSettings(memoryCadence = MemoryCadence.OFF).poolSummary()
        assertEquals(MemoryCadence.OFF, noCadence.memories)

        val zeroTypesButCadence = AppSettings(
            memoryTypes = emptySet(),
            memoryCadence = MemoryCadence.EVERY_30,
        ).poolSummary()
        assertEquals(MemoryCadence.OFF, zeroTypesButCadence.memories)
    }

    @Test
    fun `Memory-Kadenz wird unveraendert uebernommen`() {
        val summary = AppSettings(
            memoryTypes = setOf(MemoryKind.BIRTHDAY),
            memoryCadence = MemoryCadence.EVERY_120,
        ).poolSummary()

        assertEquals(MemoryCadence.EVERY_120, summary.memories)
    }

    @Test
    fun `Zufallsmodus gilt nicht als neueres zuerst`() {
        val summary = AppSettings(poolMix = PoolMix.RANDOM).poolSummary()

        assertFalse(summary.preferRecent)
    }
}
