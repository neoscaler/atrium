package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AssetBulkUploadCheckResult(
  public val action: AssetUploadAction,
  public val assetId: String? = null,
  public val id: String,
  public val isTrashed: Boolean? = null,
  public val reason: AssetRejectReason? = null,
)
