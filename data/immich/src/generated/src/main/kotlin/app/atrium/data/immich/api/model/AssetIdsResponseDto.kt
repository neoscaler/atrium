package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AssetIdsResponseDto(
  public val assetId: String,
  public val error: AssetIdErrorReason? = null,
  public val success: Boolean,
)
