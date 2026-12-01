package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class SharedLinksResponse(
  public val enabled: Boolean,
  public val sidebarWeb: Boolean,
)
