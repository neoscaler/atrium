package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class AvatarUpdate(
  public val color: UserAvatarColor? = null,
)
