package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MaintenanceLoginDto(
  public val token: String? = null,
)
