package app.atrium.core.ui

import app.atrium.core.model.FaceBox
import kotlin.math.max

/**
 * Reine Geometrie für Smart Cropping: Bei Cover-Crop (Bild füllt Container,
 * Seitenverhältnis beibehalten) wird so verschoben, dass das größte Gesicht
 * im sichtbaren Bereich bleibt (Ziel: leicht oberhalb der Mitte).
 */
object SmartCrop {

    /**
     * @return (translationX, translationY) in Pixeln, die auf ein cover-gecropptes
     *         Bild angewendet werden, damit der Gesichtsschwerpunkt sichtbar bleibt.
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
        // Cover-Crop zeichnet das Bild zentriert; nutzbarer Spielraum für Verschiebung:
        val slackX = containerWidth - imageWidth * scale
        val slackY = containerHeight - imageHeight * scale
        // Größtes Gesicht als Zielpunkt (in Container-Koordinaten vor Verschiebung)
        val target = faces.maxByOrNull { it.area }!!
        val faceX = (target.centerX * imageWidth) * scale + slackX / 2f
        val faceY = (target.centerY * imageHeight) * scale + slackY / 2f
        // Ziel auf dem Screen: horizontal Mitte, vertikal ~42 % (Gesichter sitzen oben)
        val desiredX = containerWidth / 2f
        val desiredY = containerHeight * 0.42f
        val tx = (desiredX - faceX).coerceIn(slackX, 0f)
        val ty = (desiredY - faceY).coerceIn(slackY, 0f)
        return tx to ty
    }
}
