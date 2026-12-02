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
     * @param zoom extra zoom on top of the cover scale (e.g. Ken Burns); the usable
     *             shift range shrinks/grows accordingly and the result is always
     *             clamped so the image still covers the container (no black edges)
     * @param focusX/focusY where the face should land on screen (fractions of container)
     * @return (translationX, translationY) in pixels, applied to a cover-cropped
     *         image so the face focus stays visible.
     */
    fun faceOffset(
        containerWidth: Float,
        containerHeight: Float,
        imageWidth: Int?,
        imageHeight: Int?,
        faces: List<FaceBox>,
        zoom: Float = 1f,
        focusX: Float = 0.5f,
        focusY: Float = 0.42f,
    ): Pair<Float, Float> {
        if (imageWidth == null || imageHeight == null || imageWidth <= 0 || imageHeight <= 0) {
            return 0f to 0f
        }
        if (faces.isEmpty()) return 0f to 0f
        val scale = max(
            containerWidth / imageWidth,
            containerHeight / imageHeight,
        ) * zoom
        val drawnWidth = imageWidth * scale
        val drawnHeight = imageHeight * scale
        // Cover crop draws the image centered; usable shift range is half the overflow
        val maxShiftX = (drawnWidth - containerWidth) / 2f
        val maxShiftY = (drawnHeight - containerHeight) / 2f
        // Largest face as target point (in container coordinates before the shift)
        val target = faces.maxByOrNull { it.area }!!
        val faceX = target.centerX * drawnWidth + (containerWidth - drawnWidth) / 2f
        val faceY = target.centerY * drawnHeight + (containerHeight - drawnHeight) / 2f
        val tx = (containerWidth * focusX - faceX).coerceIn(-maxShiftX, maxShiftX)
        val ty = (containerHeight * focusY - faceY).coerceIn(-maxShiftY, maxShiftY)
        return tx to ty
    }
}
