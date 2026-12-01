package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class DatabaseBackupUploadDto(
  public val `file`: String? = null,
)
