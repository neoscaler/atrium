package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class SearchExploreItem(
  public val `data`: AssetResponseDto,
  public val `value`: String,
)
