package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class AssetEditActionItemResponseDto(
  public val action: AssetEditAction,
  public val id: String,
  public val parameters: JsonElement,
)
