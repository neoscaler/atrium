package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class QueueCommandDto(
  public val command: QueueCommand,
  public val force: Boolean? = null,
)
