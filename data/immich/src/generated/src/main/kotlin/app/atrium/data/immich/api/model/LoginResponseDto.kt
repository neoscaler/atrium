package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class LoginResponseDto(
  public val accessToken: String,
  public val isAdmin: Boolean,
  public val isOnboarded: Boolean,
  public val name: String? = null,
  public val profileImagePath: String? = null,
  public val shouldChangePassword: Boolean,
  public val userEmail: String,
  public val userId: String,
)
