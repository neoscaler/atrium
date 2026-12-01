package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class DownloadResponseDto(
  public val archives: List<DownloadArchiveInfo>,
  public val totalSize: Long,
)
