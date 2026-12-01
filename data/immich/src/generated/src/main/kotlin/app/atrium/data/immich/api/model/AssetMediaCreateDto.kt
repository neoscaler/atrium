package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AssetMediaCreateDto(
  public val assetData: String,
  public val duration: Long? = null,
  public val fileCreatedAt: String,
  public val fileModifiedAt: String,
  public val filename: String? = null,
  public val isFavorite: Boolean? = null,
  public val livePhotoVideoId: String? = null,
  public val metadata: List<AssetMetadataUpsertItemDto>? = null,
  public val sidecarData: String? = null,
  public val visibility: AssetVisibility? = null,
)
