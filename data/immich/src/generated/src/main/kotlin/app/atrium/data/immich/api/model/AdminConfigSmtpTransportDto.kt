package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigSmtpTransportDto(
  public val host: String,
  public val ignoreCert: Boolean,
  public val password: String,
  public val port: Long,
  public val secure: Boolean,
  public val username: String,
)
