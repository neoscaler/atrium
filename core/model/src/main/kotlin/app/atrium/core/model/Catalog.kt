package app.atrium.core.model

data class Album(
    val id: String,
    val name: String,
    val assetCount: Long,
)

data class Person(
    val id: String,
    val name: String?,
)

data class AssetQuery(
    val albumIds: List<String>? = null,
    val personIds: List<String>? = null,
    val isFavorite: Boolean? = null,
    val takenAfter: String? = null,
    val takenBefore: String? = null,
    val size: Long = 250,
    val cursor: String? = null,
)

data class AssetPage(
    val items: List<MediaAsset>,
    val nextCursor: String?,
)
