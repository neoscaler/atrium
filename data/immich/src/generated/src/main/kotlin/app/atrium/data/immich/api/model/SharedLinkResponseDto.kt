package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class SharedLinkResponseDto(
  public val album: AlbumResponseDto? = null,
  public val allowDownload: Boolean,
  public val allowUpload: Boolean,
  public val assets: List<AssetResponseDto>,
  public val createdAt: String,
  public val description: String? = null,
  public val expiresAt: String? = null,
  public val id: String,
  public val key: String,
  public val password: String? = null,
  public val showMetadata: Boolean,
  public val slug: String? = null,
  public val type: SharedLinkType,
  public val userId: String,
)
