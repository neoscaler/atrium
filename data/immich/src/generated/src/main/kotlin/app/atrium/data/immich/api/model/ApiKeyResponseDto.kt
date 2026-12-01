package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class ApiKeyResponseDto(
  public val createdAt: String,
  public val id: String,
  public val name: String,
  public val permissions: List<Permission>,
  public val updatedAt: String,
)
