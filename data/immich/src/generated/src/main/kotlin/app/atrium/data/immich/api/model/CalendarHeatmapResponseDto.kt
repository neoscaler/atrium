package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class CalendarHeatmapResponseDto(
  public val from: String,
  public val series: List<JsonElement>,
  public val to: String,
  public val totalCount: Long,
)
