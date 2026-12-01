package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class OAuthCallbackDto(
  public val codeVerifier: String? = null,
  public val state: String? = null,
  public val url: String,
)
