package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AssetMetadataBulkDeleteItemDto(
  public val assetId: String,
  public val key: String,
)
