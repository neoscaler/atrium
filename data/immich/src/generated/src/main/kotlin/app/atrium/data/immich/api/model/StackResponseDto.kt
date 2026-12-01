package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class StackResponseDto(
  public val assets: List<AssetResponseDto>,
  public val id: String,
  public val primaryAssetId: String,
)
