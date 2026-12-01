package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class QueueStatisticsDto(
  public val active: Long,
  public val completed: Long,
  public val delayed: Long,
  public val failed: Long,
  public val paused: Long,
  public val waiting: Long,
)
