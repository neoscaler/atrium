package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AssetCopyDto(
  public val albums: Boolean? = true,
  public val favorite: Boolean? = true,
  public val sharedLinks: Boolean? = true,
  public val sidecar: Boolean? = true,
  public val sourceId: String,
  public val stack: Boolean? = true,
  public val targetId: String,
)
