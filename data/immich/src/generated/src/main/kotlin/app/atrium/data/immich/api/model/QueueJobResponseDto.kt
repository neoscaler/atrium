package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlin.collections.Map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class QueueJobResponseDto(
  public val `data`: Map<String, JsonElement>,
  public val id: String? = null,
  public val name: JobName,
  public val timestamp: Long,
)
