package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ReverseGeocodingStateResponseDto(
  public val lastImportFileName: String? = null,
  public val lastUpdate: String? = null,
)
