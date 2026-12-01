package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class SearchAssetResponseDto(
  public val count: Long,
  public val facets: List<SearchFacetResponseDto>,
  public val items: List<AssetResponseDto>,
  public val nextCursor: String? = null,
)
