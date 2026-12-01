package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ActivityResponseDto(
  public val assetId: String? = null,
  public val comment: String? = null,
  public val createdAt: String,
  public val id: String,
  public val type: ReactionType,
  public val user: UserResponseDto,
)
