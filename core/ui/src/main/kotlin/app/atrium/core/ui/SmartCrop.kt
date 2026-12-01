package app.atrium.core.ui

import app.atrium.core.model.FaceBox
import kotlin.math.max

/**
 * Pure geometry for smart cropping: with cover crop (image fills container,
 * aspect ratio preserved) it is shifted so the largest face stays in the
 * visible area (goal: slightly above center).
 */
object SmartCrop {

    /**
     * @return (translationX, translationY) in pixels, applied to a cover-cropped
     *         image so the face focus stays visible.
     */
    fun faceOffset(
        containerWidth: Float,
        containerHeight: Float,
        imageWidth: Int?,
        imageHeight: Int?,
        faces: List<FaceBox>,
    ): Pair<Float, Float> {
        if (imageWidth == null || imageHeight == null || imageWidth <= 0 || imageHeight <= 0) {
            return 0f to 0f
        }
        if (faces.isEmpty()) return 0f to 0f
        val scale = max(
            containerWidth / imageWidth,
            containerHeight / imageHeight,
        )
        // Cover crop draws the image centered; usable slack for the shift:
        val slackX = containerWidth - imageWidth * scale
        val slackY = containerHeight - imageHeight * scale
        // Largest face as target point (in container coordinates before the shift)
        val target = faces.maxByOrNull { it.area }!!
        val faceX = (target.centerX * imageWidth) * scale + slackX / 2f
        val faceY = (target.centerY * imageHeight) * scale + slackY / 2f
        // Target on screen: horizontal center, vertical ~42 % (faces sit up top)
        val desiredX = containerWidth / 2f
        val desiredY = containerHeight * 0.42f
        val tx = (desiredX - faceX).coerceIn(slackX, 0f)
        val ty = (desiredY - faceY).coerceIn(slackY, 0f)
        return tx to ty
    }
}
