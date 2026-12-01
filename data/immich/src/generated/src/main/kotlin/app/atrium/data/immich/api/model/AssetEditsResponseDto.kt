package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AssetEditsResponseDto(
  public val assetId: String,
  public val edits: List<AssetEditActionItemResponseDto>,
)
