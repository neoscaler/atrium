package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class TagBulkAssetsResponseDto(
  public val count: Long,
)
