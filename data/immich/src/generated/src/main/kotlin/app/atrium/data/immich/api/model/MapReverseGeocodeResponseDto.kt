package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MapReverseGeocodeResponseDto(
  public val city: String? = null,
  public val country: String? = null,
  public val state: String? = null,
)
