package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class AssetFaceResponseDto(
  public val boundingBoxX1: Long,
  public val boundingBoxX2: Long,
  public val boundingBoxY1: Long,
  public val boundingBoxY2: Long,
  public val id: String,
  public val imageHeight: Long,
  public val imageWidth: Long,
  public val person: JsonElement,
  public val sourceType: SourceType? = null,
)
