package app.atrium.core.model

data class Album(
    val id: String,
    val name: String,
    val assetCount: Long,
    /** Immich album cover (`albumThumbnailAssetId`). */
    val coverUrl: String? = null,
    /** Newest asset in the album (ISO), for chronological album ordering. */
    val latestAssetAt: String? = null,
)

data class Person(
    val id: String,
    val name: String?,
)

data class Tag(
    val id: String,
    val name: String,
)

/** Capture-date order of a query result. */
enum class AssetOrdering { NEWEST_FIRST, OLDEST_FIRST }

data class AssetQuery(
    val albumIds: List<String>? = null,
    val personIds: List<String>? = null,
    val tagIds: List<String>? = null,
    val hasAlbums: Boolean? = null,
    val hasPeople: Boolean? = null,
    val hasTags: Boolean? = null,
    val mediaKind: MediaKind? = null,
    val isFavorite: Boolean? = null,
    val takenAfter: String? = null,
    val takenBefore: String? = null,
    val size: Long = 250,
    val cursor: String? = null,
    /** Request EXIF (city/country, original capture date). */
    val withExif: Boolean = false,
    /** Request people per asset (only needed for the memory badge). */
    val withPeople: Boolean = false,
    val excludedAlbumIds: Set<String> = emptySet(),
    val excludedPersonIds: Set<String> = emptySet(),
    val excludedTagIds: Set<String> = emptySet(),
    /** Minimum EXIF rating; null = off. */
    val minRating: Int? = null,
    /** Album story order is oldest first; everything else defaults to newest first. */
    val order: AssetOrdering = AssetOrdering.NEWEST_FIRST,
)

data class AssetPage(
    val items: List<MediaAsset>,
    val nextCursor: String?,
)

/** Gemeinsame Abbildung von Auswahl, Ausschlüssen und Jahr auf eine Abfrage. */
fun MediaFilter.toAssetQuery(): AssetQuery = AssetQuery(
    albumIds = albumIds.toList().takeIf { it.isNotEmpty() },
    personIds = personIds.toList().takeIf { it.isNotEmpty() },
    tagIds = tagIds.toList().takeIf { it.isNotEmpty() },
    isFavorite = if (favoritesOnly) true else null,
    takenAfter = takenFromYear?.let { yearStartIso(it) },
    excludedAlbumIds = excludedAlbumIds,
    excludedPersonIds = excludedPersonIds,
    excludedTagIds = excludedTagIds,
    minRating = minRating,
)
