package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class UsageByUserDto(
  public val photos: Long,
  public val quotaSizeInBytes: Long? = null,
  public val usage: Long,
  public val usagePhotos: Long,
  public val usageVideos: Long,
  public val userId: String,
  public val userName: String,
  public val videos: Long,
)
