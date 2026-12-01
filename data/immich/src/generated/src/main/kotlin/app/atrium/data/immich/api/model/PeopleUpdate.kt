package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class PeopleUpdate(
  public val enabled: Boolean? = null,
  public val minimumFaces: Long? = null,
  public val sidebarWeb: Boolean? = null,
  public val updateStrategy: PersonUpdateStrategy? = null,
)
