package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class StringFilterNullable(
  public val eq: String? = null,
  public val `in`: List<String>? = null,
  public val ne: String? = null,
  public val notIn: List<String>? = null,
)
