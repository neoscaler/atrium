package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class QueueDeleteDto(
  public val failed: Boolean? = null,
)
