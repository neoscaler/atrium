package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AssetFileResponseDto(
  public val createdAt: String,
  public val id: String,
  public val isEdited: Boolean,
  public val isProgressive: Boolean,
  public val isTransparent: Boolean,
  public val path: String,
  public val type: AssetFileType,
  public val updatedAt: String,
)
