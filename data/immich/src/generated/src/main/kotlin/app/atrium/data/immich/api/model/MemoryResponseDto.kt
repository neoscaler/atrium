package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class MemoryResponseDto(
  public val assets: List<AssetResponseDto>,
  public val createdAt: String,
  public val `data`: MemoryDataDto,
  public val deletedAt: String? = null,
  public val hideAt: String? = null,
  public val id: String,
  public val isSaved: Boolean,
  public val memoryAt: String,
  public val ownerId: String,
  public val seenAt: String? = null,
  public val showAt: String? = null,
  public val type: MemoryType,
  public val updatedAt: String,
)
