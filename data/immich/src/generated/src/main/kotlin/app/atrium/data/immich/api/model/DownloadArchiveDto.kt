package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class DownloadArchiveDto(
  public val archiveName: String? = null,
  public val assetIds: List<String>,
  public val edited: Boolean? = null,
)
