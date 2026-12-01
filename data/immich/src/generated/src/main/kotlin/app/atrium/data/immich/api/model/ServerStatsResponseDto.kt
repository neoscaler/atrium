package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class ServerStatsResponseDto(
  public val photos: Long,
  public val usage: Long,
  public val usageByUser: List<UsageByUserDto>,
  public val usagePhotos: Long,
  public val usageVideos: Long,
  public val videos: Long,
)
