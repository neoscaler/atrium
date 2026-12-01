package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class OAuthConfigDto(
  public val codeChallenge: String? = null,
  public val redirectUri: String,
  public val state: String? = null,
)
