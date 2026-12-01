package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class AlbumsAddAssetsResponseDto(
  public val error: BulkIdErrorReason? = null,
  public val success: Boolean,
)
