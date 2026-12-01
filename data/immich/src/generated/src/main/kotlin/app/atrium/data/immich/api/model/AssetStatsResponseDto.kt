package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class AssetStatsResponseDto(
  public val images: Long,
  public val total: Long,
  public val videos: Long,
)
