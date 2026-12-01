package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class SyncAckDto(
  public val ack: String,
  public val type: SyncEntityType,
)
