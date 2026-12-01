package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class SharedLinkCreateDto(
  public val albumId: String? = null,
  public val allowDownload: Boolean? = true,
  public val allowUpload: Boolean? = false,
  public val assetIds: List<String>? = null,
  public val description: String? = null,
  public val expiresAt: String? = null,
  public val password: String? = null,
  public val showMetadata: Boolean? = true,
  public val slug: String? = null,
  public val type: SharedLinkType,
)
