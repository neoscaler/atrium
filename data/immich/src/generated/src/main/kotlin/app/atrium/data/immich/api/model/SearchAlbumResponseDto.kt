package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class SearchAlbumResponseDto(
  public val count: Long,
  public val facets: List<SearchFacetResponseDto>,
  public val items: List<AlbumResponseDto>,
  public val total: Long,
)
