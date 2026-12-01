package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PartnerResponseDto(
  public val avatarColor: UserAvatarColor,
  public val email: String,
  public val id: String,
  public val inTimeline: Boolean? = null,
  public val name: String? = null,
  public val profileChangedAt: String,
  public val profileImagePath: String? = null,
)
