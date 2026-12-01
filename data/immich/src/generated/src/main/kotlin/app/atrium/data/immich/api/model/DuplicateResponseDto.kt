package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class DuplicateResponseDto(
  public val assets: List<AssetResponseDto>,
  public val duplicateId: String,
  public val suggestedKeepAssetIds: List<String>,
)
