package app.atrium.core.ui

import app.atrium.core.model.FaceBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartCropTest {

    @Test
    fun noFacesOrNoSize_noOffset() {
        assertEquals(0f to 0f, SmartCrop.faceOffset(1000f, 500f, 4000, 3000, emptyList()))
        assertEquals(0f to 0f, SmartCrop.faceOffset(1000f, 500f, null, null, listOf(FaceBox(0f, 0f, 1f, 1f))))
    }

    @Test
    fun portraitImageInLandscapeContainer_shiftsDownToKeepFace() {
        // Container 2000x1000, Bild 1000x2000 (hochkant): scale = 2.0, slackX = 0, slackY = -3000
        val faces = listOf(FaceBox(0.4f, 0.75f, 0.6f, 0.85f)) // centerY = 0.8
        val (tx, ty) = SmartCrop.faceOffset(2000f, 1000f, 1000, 2000, faces)
        assertEquals(0f, tx, 0.001f)
        // faceY = 0.8 * 2000 * 2.0 + (-3000/2) = 3200 - 1500 = 1700; desiredY = 420; ty = -1280
        assertEquals(-1280f, ty, 0.01f)
    }

    @Test
    fun largestFaceWins() {
        val small = FaceBox(0.1f, 0.1f, 0.15f, 0.15f)
        val big = FaceBox(0.7f, 0.7f, 0.95f, 0.95f)
        val (tx1, ty1) = SmartCrop.faceOffset(2000f, 1000f, 1000, 2000, listOf(small, big))
        val (tx2, ty2) = SmartCrop.faceOffset(2000f, 1000f, 1000, 2000, listOf(big))
        assertEquals(tx2, tx1, 0.001f)
        assertEquals(ty2, ty1, 0.001f)
        // big face center (0.825, 0.825): faceY = 0.825*2000*2 - 1500 = 3300-1500 = 1800; ty = 420-1800 = -1380
        assertEquals(-1380f, ty1, 0.01f)
    }

    @Test
    fun offsetStaysWithinSlack() {
        // Gesicht extrem unten: Verschiebung darf slack nicht überschreiten
        val faces = listOf(FaceBox(0.4f, 0.98f, 0.6f, 1.0f))
        val (_, ty) = SmartCrop.faceOffset(2000f, 1000f, 1000, 2000, faces)
        assertTrue("ty=$ty must be within [-3000, 0]", ty in -3000f..0f)
    }
}
