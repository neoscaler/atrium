package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MemoryUpdateDto(
  public val isSaved: Boolean? = null,
  public val memoryAt: String? = null,
  public val seenAt: String? = null,
)
