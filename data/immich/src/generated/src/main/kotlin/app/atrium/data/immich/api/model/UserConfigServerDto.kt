package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class UserConfigServerDto(
  public val externalDomain: String,
  public val loginPageMessage: String,
  public val publicUsers: Boolean,
)
