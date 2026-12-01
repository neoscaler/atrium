package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class IntegrityReportResponseDto(
  public val items: List<JsonElement>,
  public val nextCursor: String? = null,
)
