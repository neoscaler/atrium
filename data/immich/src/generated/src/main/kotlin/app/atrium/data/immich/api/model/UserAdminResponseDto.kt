package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class UserAdminResponseDto(
  public val avatarColor: UserAvatarColor,
  public val clusterGroupId: String,
  public val createdAt: String,
  public val deletedAt: String? = null,
  public val email: String,
  public val id: String,
  public val isAdmin: Boolean,
  public val license: JsonElement,
  public val name: String? = null,
  public val oauthId: String? = null,
  public val profileChangedAt: String,
  public val profileImagePath: String? = null,
  public val quotaSizeInBytes: Long? = null,
  public val quotaUsageInBytes: Long? = null,
  public val shouldChangePassword: Boolean,
  public val status: UserStatus,
  public val storageLabel: String? = null,
  public val updatedAt: String,
)
