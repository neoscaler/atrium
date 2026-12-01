package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AssetStackResponseDto(
  public val assetCount: Long,
  public val id: String,
  public val primaryAssetId: String,
)
