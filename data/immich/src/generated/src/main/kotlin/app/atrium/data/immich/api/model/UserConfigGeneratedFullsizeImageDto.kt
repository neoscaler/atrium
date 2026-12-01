package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class UserConfigGeneratedFullsizeImageDto(
  public val enabled: Boolean,
)
