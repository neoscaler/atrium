package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class SharedLinkEditDto(
  public val allowDownload: Boolean? = null,
  public val allowUpload: Boolean? = null,
  public val description: String? = null,
  public val expiresAt: String? = null,
  public val password: String? = null,
  public val showMetadata: Boolean? = null,
  public val slug: String? = null,
)
