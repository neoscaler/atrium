package app.atrium.`data`.immich.api.model

import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ServerStorageResponseDto(
  public val diskAvailable: String,
  public val diskAvailableRaw: Long,
  public val diskSize: String,
  public val diskSizeRaw: Long,
  public val diskUsagePercentage: Double,
  public val diskUse: String,
  public val diskUseRaw: Long,
)
