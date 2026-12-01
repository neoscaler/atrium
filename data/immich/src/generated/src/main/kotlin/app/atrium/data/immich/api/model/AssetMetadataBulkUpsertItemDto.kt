package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.Map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class AssetMetadataBulkUpsertItemDto(
  public val assetId: String,
  public val key: String,
  public val `value`: Map<String, JsonElement>,
)
