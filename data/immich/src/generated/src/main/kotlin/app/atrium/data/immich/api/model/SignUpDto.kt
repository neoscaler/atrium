package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class SignUpDto(
  public val email: String,
  public val name: String? = null,
  public val password: String,
)
