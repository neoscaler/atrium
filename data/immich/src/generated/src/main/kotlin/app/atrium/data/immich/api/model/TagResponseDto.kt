package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class TagResponseDto(
  public val color: String? = null,
  public val createdAt: String,
  public val id: String,
  public val name: String,
  public val parentId: String? = null,
  public val updatedAt: String,
  public val `value`: String,
)
