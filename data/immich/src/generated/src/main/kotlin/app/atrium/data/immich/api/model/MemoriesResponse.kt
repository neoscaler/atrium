package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class MemoriesResponse(
  public val duration: Long,
  public val enabled: Boolean,
  public val sidebarWeb: Boolean,
)
