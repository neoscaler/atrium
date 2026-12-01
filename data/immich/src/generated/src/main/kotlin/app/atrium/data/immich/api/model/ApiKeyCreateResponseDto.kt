package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class ApiKeyCreateResponseDto(
  public val apiKey: ApiKeyResponseDto,
  public val createdAt: String,
  public val id: String,
  public val name: String,
  public val permissions: List<Permission>,
  public val secret: String,
  public val updatedAt: String,
)
