package app.atrium.`data`.immich.api.model

import kotlin.Double
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class NumberFilterNullable(
  public val eq: Double? = null,
  public val gt: Double? = null,
  public val gte: Double? = null,
  public val `in`: List<Double>? = null,
  public val lt: Double? = null,
  public val lte: Double? = null,
  public val ne: Double? = null,
  public val notIn: List<Double>? = null,
)
