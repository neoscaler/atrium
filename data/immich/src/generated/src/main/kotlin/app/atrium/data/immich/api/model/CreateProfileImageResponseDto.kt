package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class CreateProfileImageResponseDto(
  public val profileChangedAt: String,
  public val profileImagePath: String,
  public val userId: String,
)
