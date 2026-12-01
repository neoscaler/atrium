package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MemoryDataDto(
  public val personId: String? = null,
  public val personName: String? = null,
  public val year: Long,
)
