package app.atrium.`data`.immich.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AssetBulkUploadCheckResponseDto(
  public val results: List<AssetBulkUploadCheckResult>,
)
