package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class LogoutResponseDto(
  public val redirectUri: String,
  public val successful: Boolean,
)
