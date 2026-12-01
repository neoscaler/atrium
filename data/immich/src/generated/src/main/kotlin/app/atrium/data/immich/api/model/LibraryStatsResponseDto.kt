package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class LibraryStatsResponseDto(
  public val photos: Long,
  public val total: Long,
  public val usage: Long,
  public val videos: Long,
)
