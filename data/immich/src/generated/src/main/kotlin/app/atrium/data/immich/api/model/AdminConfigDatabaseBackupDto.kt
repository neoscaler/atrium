package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigDatabaseBackupDto(
  public val cronExpression: String,
  public val enabled: Boolean,
  public val keepLastAmount: Long,
)
