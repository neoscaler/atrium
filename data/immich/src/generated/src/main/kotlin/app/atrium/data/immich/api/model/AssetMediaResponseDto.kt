package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AssetMediaResponseDto(
  public val id: String,
  public val status: AssetMediaStatus,
)
