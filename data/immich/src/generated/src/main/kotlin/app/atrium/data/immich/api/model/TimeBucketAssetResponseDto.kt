package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class TimeBucketAssetResponseDto(
  public val city: List<String?>? = null,
  public val country: List<String?>? = null,
  public val createdAt: List<String>,
  public val duration: List<Long?>,
  public val fileCreatedAt: List<String>,
  public val id: List<String>,
  public val isFavorite: List<Boolean>,
  public val isImage: List<Boolean>,
  public val isTrashed: List<Boolean>,
  public val latitude: List<Double?>? = null,
  public val livePhotoVideoId: List<String?>,
  public val localOffsetHours: List<Double>,
  public val longitude: List<Double?>? = null,
  public val ownerId: List<String>,
  public val projectionType: List<String?>,
  public val ratio: List<Double>,
  public val stack: List<List<String>?>? = null,
  public val thumbhash: List<String?>,
  public val visibility: List<AssetVisibility>,
)
