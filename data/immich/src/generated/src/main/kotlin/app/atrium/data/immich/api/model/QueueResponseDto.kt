package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class QueueResponseDto(
  public val isPaused: Boolean,
  public val name: QueueName,
  public val statistics: QueueStatisticsDto,
)
