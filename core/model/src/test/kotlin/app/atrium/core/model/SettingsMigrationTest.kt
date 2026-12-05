package app.atrium.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsMigrationTest {

    @Test
    fun `Videoprozent landet auf der naechsten Leiterstufe`() {
        assertEquals(VideoMix.OFF, legacyVideoMix(showVideos = false, sharePercent = 50))
        assertEquals(VideoMix.OFF, legacyVideoMix(showVideos = true, sharePercent = 0))
        assertEquals(VideoMix.ONE_IN_100, legacyVideoMix(showVideos = true, sharePercent = 1))
        assertEquals(VideoMix.ONE_IN_50, legacyVideoMix(showVideos = true, sharePercent = 2))
        assertEquals(VideoMix.ONE_IN_50, legacyVideoMix(showVideos = true, sharePercent = 3))
        assertEquals(VideoMix.ONE_IN_20, legacyVideoMix(showVideos = true, sharePercent = 5))
        assertEquals(VideoMix.ONE_IN_10, legacyVideoMix(showVideos = true, sharePercent = 10))
        assertEquals(VideoMix.ONE_IN_4, legacyVideoMix(showVideos = true, sharePercent = 50))
        assertEquals(VideoMix.ONLY, legacyVideoMix(showVideos = true, sharePercent = 100))
    }

    @Test
    fun `Memory-Anteil wird zur stuendlichen Kadenz`() {
        val types = setOf(MemoryKind.ON_THIS_DAY)

        assertEquals(MemoryCadence.OFF, legacyMemoryCadence(emptySet(), 10))
        assertEquals(MemoryCadence.OFF, legacyMemoryCadence(types, 0))
        assertEquals(MemoryCadence.EVERY_60, legacyMemoryCadence(types, 10))
    }

    @Test
    fun `einzelne Overlay-Schalter werden zur Stufe`() {
        assertEquals(PhotoInfo.OFF, legacyPhotoInfo(false, false, false, false))
        assertEquals(PhotoInfo.MINIMAL, legacyPhotoInfo(true, false, false, false))
        assertEquals(
            PhotoInfo(placeDate = true, camera = true),
            legacyPhotoInfo(false, false, true, false),
        )
        assertEquals(
            PhotoInfo(placeDate = true, people = true),
            legacyPhotoInfo(true, true, false, false),
        )
        assertEquals(PhotoInfo.OFF, legacyPhotoInfoMode("OFF"))
        assertEquals(PhotoInfo.MINIMAL, legacyPhotoInfoMode("MINIMAL"))
        assertEquals(
            PhotoInfo(placeDate = true, people = true, camera = true, description = true),
            legacyPhotoInfoMode("FULL"),
        )
        assertEquals(null, legacyPhotoInfoMode("UNKNOWN"))
    }
}
