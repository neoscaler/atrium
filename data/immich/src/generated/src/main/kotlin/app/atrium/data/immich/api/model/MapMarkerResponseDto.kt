package app.atrium.`data`.immich.api.model

import kotlin.Double
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MapMarkerResponseDto(
  public val city: String? = null,
  public val country: String? = null,
  public val id: String,
  public val lat: Double,
  public val lon: Double,
  public val state: String? = null,
)
