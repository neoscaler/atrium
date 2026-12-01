package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class EmailNotificationsResponse(
  public val albumInvite: Boolean,
  public val albumUpdate: Boolean,
  public val enabled: Boolean,
)
