package app.atrium.core.ui

/**
 * Framing policy for the fullscreen player.
 *
 * A landscape window always fills edge to edge: portraits as a side-by-side
 * pair, everything else as a full-bleed cover crop. A portrait window shows
 * the whole image on a blurred fill, so nothing is cut off and no black band
 * can appear.
 */
object PlayerLayout {

    enum class Mode {
        /** Cover crop, image fills the window on all sides. */
        FULL_BLEED,

        /** Two portraits side by side, each cover-cropped. */
        PORTRAIT_DUO,

        /** Whole image centered on a blurred fill of the same asset. */
        FIT_BLUR,
    }

    fun mode(windowWidth: Int, windowHeight: Int, assetWidth: Int?, assetHeight: Int?): Mode {
        if (windowWidth <= 0 || windowHeight <= 0) return Mode.FULL_BLEED
        if (windowWidth < windowHeight) return Mode.FIT_BLUR
        val portraitAsset = assetWidth != null && assetHeight != null &&
            assetWidth > 0 && assetHeight > assetWidth
        return if (portraitAsset) Mode.PORTRAIT_DUO else Mode.FULL_BLEED
    }
}
