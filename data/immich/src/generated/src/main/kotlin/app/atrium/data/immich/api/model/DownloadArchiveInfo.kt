package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class DownloadArchiveInfo(
  public val assetIds: List<String>,
  public val size: Long,
)
