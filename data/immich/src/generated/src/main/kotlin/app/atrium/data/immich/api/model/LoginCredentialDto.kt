package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class LoginCredentialDto(
  public val email: String,
  public val password: String,
)
