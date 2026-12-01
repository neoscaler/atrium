package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class DownloadResponse(
  public val archiveSize: Long,
  public val includeEmbeddedVideos: Boolean,
)
