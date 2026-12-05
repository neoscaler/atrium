package app.atrium.core.model

/** Optional library numbers from Immich, only available with the `asset.statistics` scope. */
data class LibraryStats(
    val total: Long,
    val images: Long,
    val videos: Long,
    /** Assets matching the current source and exclusions. */
    val poolTotal: Long,
)
