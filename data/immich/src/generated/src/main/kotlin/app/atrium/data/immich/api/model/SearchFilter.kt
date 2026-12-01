package app.atrium.`data`.immich.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class SearchFilter(
  public val albumIds: IdsFilter? = null,
  public val checksum: StringFilter? = null,
  public val city: StringFilterNullable? = null,
  public val country: StringFilterNullable? = null,
  public val createdAt: DateFilter? = null,
  public val description: StringPatternFilter? = null,
  public val encodedVideoPath: StringFilter? = null,
  public val fileSizeInBytes: NumberFilter? = null,
  public val hasAlbums: BoolFilter? = null,
  public val hasPeople: BoolFilter? = null,
  public val hasTags: BoolFilter? = null,
  public val id: IdFilter? = null,
  public val isEncoded: BoolFilter? = null,
  public val isFavorite: BoolFilter? = null,
  public val isMotion: BoolFilter? = null,
  public val isOffline: BoolFilter? = null,
  public val lensModel: StringFilterNullable? = null,
  public val libraryId: IdFilterNullable? = null,
  public val make: StringFilterNullable? = null,
  public val model: StringFilterNullable? = null,
  public val ocr: StringSimilarityFilter? = null,
  public val or: List<SearchFilterBranch>? = null,
  public val originalFileName: StringPatternFilter? = null,
  public val originalPath: StringPatternFilter? = null,
  public val personIds: IdsFilter? = null,
  public val rating: NumberFilterNullable? = null,
  public val state: StringFilterNullable? = null,
  public val tagIds: IdsFilter? = null,
  public val takenAt: DateFilter? = null,
  public val trashedAt: DateFilterNullable? = null,
  public val type: EnumFilterAssetType? = null,
  public val updatedAt: DateFilter? = null,
  public val visibility: EnumFilterAssetVisibility? = null,
)
