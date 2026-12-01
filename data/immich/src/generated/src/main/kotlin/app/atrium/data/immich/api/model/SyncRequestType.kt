package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class SyncRequestType {
  @SerialName("AlbumsV2")
  ALBUMS_V2,
  @SerialName("AlbumUsersV1")
  ALBUM_USERS_V1,
  @SerialName("AlbumToAssetsV1")
  ALBUM_TO_ASSETS_V1,
  @SerialName("AlbumAssetsV2")
  ALBUM_ASSETS_V2,
  @SerialName("AlbumAssetExifsV1")
  ALBUM_ASSET_EXIFS_V1,
  @SerialName("AssetsV2")
  ASSETS_V2,
  @SerialName("AssetExifsV1")
  ASSET_EXIFS_V1,
  @SerialName("AssetEditsV1")
  ASSET_EDITS_V1,
  @SerialName("AssetMetadataV1")
  ASSET_METADATA_V1,
  @SerialName("AssetOcrV1")
  ASSET_OCR_V1,
  @SerialName("AuthUsersV1")
  AUTH_USERS_V1,
  @SerialName("AuthUsersV2")
  AUTH_USERS_V2,
  @SerialName("MemoriesV1")
  MEMORIES_V1,
  @SerialName("MemoriesV2")
  MEMORIES_V2,
  @SerialName("MemoryToAssetsV1")
  MEMORY_TO_ASSETS_V1,
  @SerialName("MemoryToAssetsV2")
  MEMORY_TO_ASSETS_V2,
  @SerialName("PartnersV1")
  PARTNERS_V1,
  @SerialName("PartnerAssetsV2")
  PARTNER_ASSETS_V2,
  @SerialName("PartnerAssetExifsV1")
  PARTNER_ASSET_EXIFS_V1,
  @SerialName("PartnerStacksV1")
  PARTNER_STACKS_V1,
  @SerialName("StacksV1")
  STACKS_V1,
  @SerialName("UsersV1")
  USERS_V1,
  @SerialName("PeopleV1")
  PEOPLE_V1,
  @SerialName("AssetFacesV2")
  ASSET_FACES_V2,
  @SerialName("AssetFacesV3")
  ASSET_FACES_V3,
  @SerialName("UserMetadataV1")
  USER_METADATA_V1,
  @SerialName("PendingResetV1")
  PENDING_RESET_V1,
  ;

  public fun serialName(): String = SyncRequestType.serializer().descriptor.getElementName(this.ordinal)
}
