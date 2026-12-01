package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class TagsUpdate(
  public val enabled: Boolean? = null,
  public val sidebarWeb: Boolean? = null,
)
