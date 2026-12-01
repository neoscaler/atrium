package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class IdsFilter(
  public val all: List<String>? = null,
  public val any: List<String>? = null,
  public val none: List<String>? = null,
)
