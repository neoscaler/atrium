package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class StringPatternFilter(
  public val endsWith: String? = null,
  public val eq: String? = null,
  public val `in`: List<String>? = null,
  public val like: String? = null,
  public val ne: String? = null,
  public val notIn: List<String>? = null,
  public val notLike: String? = null,
  public val startsWith: String? = null,
)
