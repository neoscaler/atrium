package app.atrium.feature.settings

import app.atrium.core.model.AppSettings
import app.atrium.core.model.PoolMix

internal const val VIDEO_ONLY_PERCENT = 100

internal enum class PoolContent {
    PHOTOS,
    PHOTOS_AND_VIDEOS,
    VIDEOS_ONLY,
}

/** Inhalt der Mix-Zeile in "Was läuft". */
internal data class PoolSummary(
    val content: PoolContent,
    val memories: Boolean,
    val preferRecent: Boolean,
) {
    val videoOnly: Boolean get() = content == PoolContent.VIDEOS_ONLY
}

/** Reihenfolge der Ausschluss-Teile; die Lokalisierung passiert im UI. */
internal enum class ExclusionPart {
    YEAR,
    RATING,
    ALBUMS,
    PEOPLE,
    TAGS,
}

internal fun AppSettings.poolSummary(): PoolSummary {
    val videoOnly = showVideos && videoSharePercent >= VIDEO_ONLY_PERCENT
    return PoolSummary(
        content = when {
            videoOnly -> PoolContent.VIDEOS_ONLY
            !showVideos -> PoolContent.PHOTOS
            else -> PoolContent.PHOTOS_AND_VIDEOS
        },
        memories = memoryTypes.isNotEmpty() && !videoOnly,
        preferRecent = poolMix != PoolMix.RANDOM,
    )
}

/** Stabile Reihenfolge: Jahr, Bewertung, Alben, Personen, Tags. */
internal fun AppSettings.exclusionSummaryParts(): List<ExclusionPart> = buildList {
    if (takenFromYear != null) add(ExclusionPart.YEAR)
    if (minRating != null) add(ExclusionPart.RATING)
    if (excludedAlbumIds.isNotEmpty()) add(ExclusionPart.ALBUMS)
    if (excludedPersonIds.isNotEmpty()) add(ExclusionPart.PEOPLE)
    if (excludedTagIds.isNotEmpty()) add(ExclusionPart.TAGS)
}

internal val AppSettings.hasActiveExclusions: Boolean
    get() = exclusions.isActive
