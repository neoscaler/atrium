package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class CreateAlbumDto(
  public val albumName: String,
  public val albumUsers: List<AlbumUserCreateDto>? = null,
  public val assetIds: List<String>? = null,
  public val description: String? = null,
)
