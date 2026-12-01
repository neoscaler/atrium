package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class UpdateAssetDto(
  public val dateTimeOriginal: String? = null,
  public val description: String? = null,
  public val isFavorite: Boolean? = null,
  public val latitude: Double? = null,
  public val livePhotoVideoId: String? = null,
  public val longitude: Double? = null,
  public val rating: Long? = null,
  public val visibility: AssetVisibility? = null,
)
