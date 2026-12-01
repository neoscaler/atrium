package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class UserConfigPasswordLoginDto(
  public val enabled: Boolean,
)
