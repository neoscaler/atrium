package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PeopleUserResponseDto(
  public val avatarColor: UserAvatarColor,
  public val email: String,
  public val id: String,
  public val name: String? = null,
  public val profileChangedAt: String,
  public val profileImagePath: String? = null,
  public val role: PersonUserRole,
)
