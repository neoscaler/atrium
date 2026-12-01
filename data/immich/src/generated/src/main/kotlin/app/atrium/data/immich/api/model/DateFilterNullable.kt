package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class DateFilterNullable(
  public val eq: String? = null,
  public val gt: String? = null,
  public val gte: String? = null,
  public val lt: String? = null,
  public val lte: String? = null,
  public val ne: String? = null,
)
