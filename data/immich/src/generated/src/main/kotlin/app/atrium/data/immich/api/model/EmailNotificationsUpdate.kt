package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class EmailNotificationsUpdate(
  public val albumInvite: Boolean? = null,
  public val albumUpdate: Boolean? = null,
  public val enabled: Boolean? = null,
)
