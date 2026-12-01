package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AlbumUserCreateDto(
  public val role: AlbumUserRole,
  public val userId: String,
)
