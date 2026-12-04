package app.atrium.feature.settings

import app.atrium.core.model.AppSettings

internal const val VIDEO_ONLY_PERCENT = 100

internal enum class PoolContent {
    PHOTOS,
    PHOTOS_AND_VIDEOS,
    VIDEOS_ONLY,
}

/** Was die Pool-Zusammenfassung über der Karte "What plays" aussagt. */
internal data class PoolSummary(
    val content: PoolContent,
    val memories: Boolean,
    val fromYear: Int?,
)

internal fun AppSettings.poolSummary(): PoolSummary {
    val videoOnly = showVideos && videoSharePercent >= VIDEO_ONLY_PERCENT
    return PoolSummary(
        content = when {
            videoOnly -> PoolContent.VIDEOS_ONLY
            !showVideos -> PoolContent.PHOTOS
            else -> PoolContent.PHOTOS_AND_VIDEOS
        },
        memories = memoryTypes.isNotEmpty() && !videoOnly,
        fromYear = takenFromYear,
    )
}
