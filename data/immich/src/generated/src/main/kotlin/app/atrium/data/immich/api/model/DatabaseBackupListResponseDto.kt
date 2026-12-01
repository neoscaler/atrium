package app.atrium.`data`.immich.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class DatabaseBackupListResponseDto(
  public val backups: List<DatabaseBackupDto>,
)
