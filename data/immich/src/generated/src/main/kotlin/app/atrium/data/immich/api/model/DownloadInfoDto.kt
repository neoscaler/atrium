package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class DownloadInfoDto(
  public val albumId: String? = null,
  public val archiveSize: Long? = null,
  public val assetIds: List<String>? = null,
  public val userId: String? = null,
)
