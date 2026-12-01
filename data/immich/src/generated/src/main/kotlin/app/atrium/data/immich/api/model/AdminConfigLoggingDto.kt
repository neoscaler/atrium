package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigLoggingDto(
  public val enabled: Boolean,
  public val level: LogLevel,
)
