package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class AlbumUserResponseDto(
  public val role: AlbumUserRole,
  public val user: UserResponseDto,
)
