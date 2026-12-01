package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigBackupsDto(
  public val beta: Boolean? = null,
  public val database: AdminConfigDatabaseBackupDto,
)
