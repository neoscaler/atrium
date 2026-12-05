package app.atrium.feature.settings

import app.atrium.core.model.AppSettings
import app.atrium.core.model.MemoryCadence
import app.atrium.core.model.PoolMix
import app.atrium.core.model.VideoMix

internal enum class PoolContent {
    PHOTOS,
    PHOTOS_AND_VIDEOS,
    VIDEOS_ONLY,
}

/** Inhalt der Mix-Zeile in "Was läuft". */
internal data class PoolSummary(
    val content: PoolContent,
    val videos: VideoMix,
    val memories: MemoryCadence,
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

internal fun AppSettings.poolSummary(): PoolSummary =
    PoolSummary(
        content = when {
            videoMix.videoOnly -> PoolContent.VIDEOS_ONLY
            videoMix == VideoMix.OFF -> PoolContent.PHOTOS
            else -> PoolContent.PHOTOS_AND_VIDEOS
        },
        videos = videoMix,
        memories = if (videoMix.videoOnly || !memoriesEnabled) MemoryCadence.OFF else memoryCadence,
        preferRecent = poolMix != PoolMix.RANDOM,
    )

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
