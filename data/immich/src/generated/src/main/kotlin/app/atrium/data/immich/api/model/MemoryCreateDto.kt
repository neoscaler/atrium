package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class MemoryCreateDto(
  public val assetIds: List<String>? = null,
  public val `data`: MemoryDataDto,
  public val hideAt: String? = null,
  public val isSaved: Boolean? = null,
  public val memoryAt: String,
  public val seenAt: String? = null,
  public val showAt: String? = null,
  public val type: MemoryType,
)
