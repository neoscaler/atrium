package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Double
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigDuplicateDetectionDto(
  public val enabled: Boolean,
  public val maxDistance: Double,
)
