package app.atrium.`data`.immich.api.model

import kotlin.Double
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PlacesResponseDto(
  public val admin1name: String? = null,
  public val admin2name: String? = null,
  public val latitude: Double,
  public val longitude: Double,
  public val name: String,
)
