package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class QueueStatusLegacyDto(
  public val isActive: Boolean,
  public val isPaused: Boolean,
)
