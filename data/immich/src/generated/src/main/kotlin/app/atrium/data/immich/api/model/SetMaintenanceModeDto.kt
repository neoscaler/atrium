package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class SetMaintenanceModeDto(
  public val action: MaintenanceAction,
  public val restoreBackupFilename: String? = null,
  public val rollbackRepositoryId: String? = null,
  public val rollbackSnapshotId: String? = null,
)
