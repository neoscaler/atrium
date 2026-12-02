package app.atrium.core.ui

import app.atrium.core.model.FaceBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartCropTest {

    @Test
    fun noFacesOrNoSize_centerCrop() {
        assertEquals(0f to 0f, SmartCrop.cropAlignment(1000f, 500f, 4000, 3000, emptyList()))
        assertEquals(0f to 0f, SmartCrop.cropAlignment(1000f, 500f, null, null, listOf(FaceBox(0f, 0f, 1f, 1f))))
    }

    @Test
    fun portraitImageInLandscapeContainer_cropsDownToKeepFace() {
        // Container 2000x1000, image 1000x2000: drawn 4000x8000? no - cover scale
        // max(2.0, 0.5) = 2.0, drawn 2000x4000. Visible height fraction 0.25.
        val faces = listOf(FaceBox(0.4f, 0.75f, 0.6f, 0.85f)) // centerY = 0.8
        val (ax, ay) = SmartCrop.cropAlignment(2000f, 1000f, 1000, 2000, faces)
        assertEquals(0f, ax, 0.001f)
        // window start = 0.8 - 0.25*0.42 = 0.695, max 0.75 -> ay = 2*0.695/0.75 - 1
        assertEquals(0.853f, ay, 0.01f)
    }

    @Test
    fun largestFaceWins() {
        val small = FaceBox(0.1f, 0.1f, 0.15f, 0.15f)
        val big = FaceBox(0.7f, 0.7f, 0.95f, 0.95f)
        val smallOffset = SmartCrop.cropAlignment(2000f, 1000f, 1000, 2000, listOf(small, big))
        val bigOffset = SmartCrop.cropAlignment(2000f, 1000f, 1000, 2000, listOf(big))
        assertEquals(bigOffset.first, smallOffset.first, 0.001f)
        assertEquals(bigOffset.second, smallOffset.second, 0.001f)
    }

    @Test
    fun faceAtBottom_clampsToImageEnd() {
        // Window must stay inside the image: alignment never exceeds 1, so the
        // crop window ends exactly at the image edge instead of running past it.
        val (_, ay) = SmartCrop.cropAlignment(
            2000f,
            1000f,
            1000,
            2000,
            listOf(FaceBox(0.4f, 0.98f, 0.6f, 1.0f)),
        )
        assertEquals(1f, ay, 0.001f)
    }

    @Test
    fun alignmentStaysInRange_forAnyRatioOrFace() {
        val containers = listOf(2000f to 1000f, 1000f to 2000f, 1280f to 1600f, 1600f to 1280f)
        val images = listOf(4000 to 3000, 3000 to 4000, 989 to 1236, 1236 to 989, 1920 to 1080)
        val faces = listOf(
            FaceBox(0.0f, 0.0f, 0.1f, 0.1f),
            FaceBox(0.44f, 0.44f, 0.56f, 0.56f),
            FaceBox(0.9f, 0.9f, 1.0f, 1.0f),
        )
        containers.forEach { (cw, ch) ->
            images.forEach { (iw, ih) ->
                val (ax, ay) = SmartCrop.cropAlignment(cw, ch, iw, ih, faces)
                assertTrue("ax=$ax for ${cw}x$ch / ${iw}x$ih", ax in -1f..1f)
                assertTrue("ay=$ay for ${cw}x$ch / ${iw}x$ih", ay in -1f..1f)
            }
        }
    }

    @Test
    fun imageThatFitsTheAxis_staysCentered() {
        // 3:2 image in a 3:2 container needs no horizontal crop.
        val (ax, ay) = SmartCrop.cropAlignment(
            2400f,
            1600f,
            2400,
            1600,
            listOf(FaceBox(0.89f, 0.89f, 0.99f, 0.99f)),
        )
        assertEquals(0f, ax, 0.001f)
        assertEquals(0f, ay, 0.001f)
    }
}
