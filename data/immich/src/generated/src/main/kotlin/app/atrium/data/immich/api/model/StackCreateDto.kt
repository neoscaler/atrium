package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class StackCreateDto(
  public val assetIds: List<String>,
)
