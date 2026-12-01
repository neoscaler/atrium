package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ChangePasswordDto(
  public val invalidateSessions: Boolean? = false,
  public val newPassword: String,
  public val password: String,
)
