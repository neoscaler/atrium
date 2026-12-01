package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class AlbumStatisticsResponseDto(
  public val notShared: Long,
  public val owned: Long,
  public val shared: Long,
)
