package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class DownloadUpdate(
  public val archiveSize: Long? = null,
  public val includeEmbeddedVideos: Boolean? = null,
)
