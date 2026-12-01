package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigTrashDto(
  public val days: Long,
  public val enabled: Boolean,
)
