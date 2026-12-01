package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MaintenanceStatusResponseDto(
  public val action: MaintenanceAction,
  public val active: Boolean,
  public val error: String? = null,
  public val futoBackupsJobId: String? = null,
  public val progress: Long? = null,
  public val task: String? = null,
)
