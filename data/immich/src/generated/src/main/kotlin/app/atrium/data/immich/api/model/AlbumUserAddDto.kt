package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AlbumUserAddDto(
  public val role: AlbumUserRole? = null,
  public val userId: String,
)
