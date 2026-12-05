package app.atrium.feature.player

import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind

/**
 * One slide of the player: a single asset, or two portraits shown side by side
 * on a landscape screen.
 */
data class PlayerPage(
    val first: MediaAsset,
    val second: MediaAsset? = null,
) {
    val assets: List<MediaAsset> get() = listOfNotNull(first, second)
}

object PlayerPages {

    private val MediaAsset.pairsAsPortrait: Boolean
        get() = kind == MediaKind.IMAGE && isPortrait

    /**
     * Builds the page list in feed order. On a landscape screen a portrait is
     * paired with the nearest following portrait, skipping landscape photos and
     * videos in between; skipped assets still get their own page, so every asset
     * appears exactly once.
     */
    fun build(assets: List<MediaAsset>, pairPortraits: Boolean): List<PlayerPage> {
        if (!pairPortraits) return assets.map { PlayerPage(it) }

        val partner = HashMap<Int, Int>()
        val consumed = BooleanArray(assets.size)
        for (i in assets.indices) {
            if (consumed[i] || !assets[i].pairsAsPortrait) continue
            val j = (i + 1 until assets.size).firstOrNull {
                !consumed[it] && assets[it].pairsAsPortrait &&
                    assets[it].source?.kind == assets[i].source?.kind
            } ?: continue
            partner[i] = j
            consumed[j] = true
        }
        val partnerIndices = partner.values.toHashSet()
        return assets.indices
            .filterNot { it in partnerIndices }
            .map { i -> PlayerPage(assets[i], partner[i]?.let { assets[it] }) }
    }
}
