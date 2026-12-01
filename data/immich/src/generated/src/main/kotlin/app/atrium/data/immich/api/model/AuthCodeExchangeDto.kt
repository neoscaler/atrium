package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AuthCodeExchangeDto(
  public val code: String,
  public val codeVerifier: String,
)
