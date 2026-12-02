package app.atrium.core.ui

import app.atrium.core.model.FaceBox
import kotlin.math.max

/**
 * Pure geometry for smart cropping: with a cover crop the visible window is
 * shifted so the largest face stays inside the frame (goal: slightly above
 * center).
 *
 * The result is a ContentScale alignment in -1..1, not a pixel translation:
 * translating an image that was already cropped exposes a black band on the
 * opposite side. Alignment moves the crop window inside the image instead.
 */
object SmartCrop {

    /**
     * @param focusX/focusY where the face should land on screen (fractions of container)
     * @return (alignmentX, alignmentY) for ContentScale.Crop; 0,0 when the
     *         image does not need cropping on that axis or has no faces.
     */
    fun cropAlignment(
        containerWidth: Float,
        containerHeight: Float,
        imageWidth: Int?,
        imageHeight: Int?,
        faces: List<FaceBox>,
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
        )
        val target = faces.maxByOrNull { it.area }!!
        val alignmentX = axisAlignment(
            container = containerWidth,
            drawn = imageWidth * scale,
            face = target.centerX,
            focus = focusX,
        )
        val alignmentY = axisAlignment(
            container = containerHeight,
            drawn = imageHeight * scale,
            face = target.centerY,
            focus = focusY,
        )
        return alignmentX to alignmentY
    }

    /**
     * Alignment for one axis: 0 centers the crop window, -1 aligns the image
     * start, +1 its end. The window is clamped to the image, so it can never
     * run past an edge.
     */
    private fun axisAlignment(container: Float, drawn: Float, face: Float, focus: Float): Float {
        if (drawn <= container) return 0f
        val visible = (container / drawn).coerceIn(0f, 1f)
        if (visible >= 1f) return 0f
        val start = (face - visible * focus).coerceIn(0f, 1f - visible)
        return (2f * start / (1f - visible) - 1f).coerceIn(-1f, 1f)
    }
}
