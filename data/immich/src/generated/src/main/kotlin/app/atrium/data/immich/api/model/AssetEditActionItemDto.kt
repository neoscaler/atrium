package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class AssetEditActionItemDto(
  public val action: AssetEditAction,
  public val parameters: JsonElement,
)
