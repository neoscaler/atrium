package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigSmtpDto(
  public val enabled: Boolean,
  public val from: String,
  public val replyTo: String,
  public val transport: AdminConfigSmtpTransportDto,
)
