package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class MaintenanceDetectInstallStorageFolderDto(
  public val files: Long,
  public val folder: StorageFolder,
  public val readable: Boolean,
  public val writable: Boolean,
)
