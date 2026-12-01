package app.atrium.`data`.immich.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AssetEditsCreateDto(
  public val edits: List<AssetEditActionItemDto>,
)
