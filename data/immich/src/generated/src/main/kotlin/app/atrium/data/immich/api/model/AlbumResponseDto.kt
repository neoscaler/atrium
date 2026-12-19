package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AlbumResponseDto(
  public val albumName: String,
  public val albumThumbnailAssetId: String? = null,
  public val albumUsers: List<AlbumUserResponseDto>,
  public val assetCount: Long,
  public val contributorCounts: List<ContributorCountResponseDto>? = null,
  public val createdAt: String,
  public val description: String? = null,
  public val endDate: String? = null,
  public val hasSharedLink: Boolean,
  public val id: String,
  public val isActivityEnabled: Boolean,
  public val isPinned: Boolean = false,
  public val lastModifiedAssetTimestamp: String? = null,
  public val order: AssetOrder? = null,
  public val shared: Boolean,
  public val startDate: String? = null,
  public val updatedAt: String,
)
