package app.atrium.`data`.immich.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AssetMetadataBulkDeleteDto(
  public val items: List<AssetMetadataBulkDeleteItemDto>,
)
