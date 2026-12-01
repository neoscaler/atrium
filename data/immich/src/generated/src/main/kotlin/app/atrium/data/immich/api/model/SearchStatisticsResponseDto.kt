package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class SearchStatisticsResponseDto(
  public val total: Long,
)
