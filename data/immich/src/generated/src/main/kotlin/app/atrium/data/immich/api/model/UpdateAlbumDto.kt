package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class UpdateAlbumDto(
  public val albumName: String? = null,
  public val albumThumbnailAssetId: String? = null,
  public val description: String? = null,
  public val isActivityEnabled: Boolean? = null,
  public val order: AssetOrder? = null,
)
