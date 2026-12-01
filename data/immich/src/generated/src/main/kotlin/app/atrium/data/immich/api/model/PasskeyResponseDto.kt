package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PasskeyResponseDto(
  public val createdAt: String,
  public val id: String,
  public val name: String? = null,
  public val updatedAt: String,
  public val usedAt: String? = null,
)
