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
        // Face at the very bottom: shift must not exceed slack
        val faces = listOf(FaceBox(0.4f, 0.98f, 0.6f, 1.0f))
        val (_, ty) = SmartCrop.faceOffset(2000f, 1000f, 1000, 2000, faces)
        assertTrue("ty=$ty must be within [-3000, 0]", ty in -3000f..0f)
    }

    @Test
    fun offsetNeverExposesEdge_halfSlackOnly() {
        // drawn height 4000 in container 1000 -> valid shift is only +/-1500,
        // not the full slack of 3000 (that would show a black bar at the bottom)
        val faces = listOf(FaceBox(0.4f, 0.98f, 0.6f, 1.0f))
        val (_, ty) = SmartCrop.faceOffset(2000f, 1000f, 1000, 2000, faces)
        assertEquals(-1500f, ty, 0.01f)
    }

    @Test
    fun zoomShrinksUsableRange_butFaceStillTargeted() {
        // zoom 1.25 -> scale 2.5, drawn 2500x5000, maxShiftY = 2000
        val faces = listOf(FaceBox(0.4f, 0.1f, 0.6f, 0.3f)) // centerY = 0.2, near top
        val (_, ty) = SmartCrop.faceOffset(2000f, 1000f, 1000, 2000, faces, zoom = 1.25f)
        // faceY = 0.2*5000 + (1000-5000)/2 = 1000-2000 = -1000; desiredY = 420; ty = 1420, within +/-2000
        assertEquals(1420f, ty, 0.01f)
        val (_, tyClamped) = SmartCrop.faceOffset(2000f, 1000f, 1000, 2000, listOf(FaceBox(0.4f, 0.98f, 0.6f, 1.0f)), zoom = 1.25f)
        assertEquals(-2000f, tyClamped, 0.01f)
    }
}
