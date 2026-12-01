package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class QueueResponseLegacyDto(
  public val jobCounts: QueueStatisticsDto,
  public val queueStatus: QueueStatusLegacyDto,
)
