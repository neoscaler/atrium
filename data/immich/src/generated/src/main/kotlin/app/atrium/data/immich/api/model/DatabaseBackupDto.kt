package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class DatabaseBackupDto(
  public val filename: String,
  public val filesize: Long,
  public val timezone: String,
)
