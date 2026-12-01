package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class SharedLinksUpdate(
  public val enabled: Boolean? = null,
  public val sidebarWeb: Boolean? = null,
)
