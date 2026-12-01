package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class PeopleResponse(
  public val enabled: Boolean,
  public val minimumFaces: Long? = null,
  public val sidebarWeb: Boolean,
  public val updateStrategy: PersonUpdateStrategy,
)
