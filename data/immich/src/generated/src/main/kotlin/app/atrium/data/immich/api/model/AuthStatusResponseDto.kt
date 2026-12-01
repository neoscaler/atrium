package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AuthStatusResponseDto(
  public val expiresAt: String? = null,
  public val isElevated: Boolean,
  public val password: Boolean,
  public val pinCode: Boolean,
  public val pinExpiresAt: String? = null,
)
