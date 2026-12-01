package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class QueueUpdateDto(
  public val isPaused: Boolean? = null,
)
