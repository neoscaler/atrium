package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class MemoriesUpdate(
  public val duration: Long? = null,
  public val enabled: Boolean? = null,
  public val sidebarWeb: Boolean? = null,
)
