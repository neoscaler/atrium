package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class ActivityStatisticsResponseDto(
  public val comments: Long,
  public val likes: Long,
)
