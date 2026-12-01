package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class AssetResponseDto(
  public val checksum: String,
  public val createdAt: String,
  public val duplicateId: String? = null,
  public val duration: Long? = null,
  public val exifInfo: ExifResponseDto? = null,
  public val fileCreatedAt: String,
  public val fileModifiedAt: String,
  public val hasMetadata: Boolean,
  public val height: Long? = null,
  public val id: String,
  public val isArchived: Boolean,
  public val isEdited: Boolean,
  public val isFavorite: Boolean,
  public val isOffline: Boolean,
  public val isTrashed: Boolean,
  public val libraryId: String? = null,
  public val livePhotoVideoId: String? = null,
  public val localDateTime: String,
  public val originalFileName: String,
  public val originalMimeType: String? = null,
  public val originalPath: String,
  public val owner: UserResponseDto? = null,
  public val ownerId: String,
  public val people: List<PersonResponseDto>? = null,
  public val stack: JsonElement? = null,
  public val tags: List<TagResponseDto>? = null,
  public val thumbhash: String? = null,
  public val type: AssetTypeEnum,
  public val updatedAt: String,
  public val visibility: AssetVisibility,
  public val width: Long? = null,
)
