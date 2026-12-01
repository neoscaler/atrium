package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MaintenanceAuthDto(
  public val username: String,
)
