package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AssetFaceCreateDto(
  public val assetId: String,
  public val height: Long,
  public val imageHeight: Long,
  public val imageWidth: Long,
  public val personId: String,
  public val userId: String? = null,
  public val width: Long,
  public val x: Long,
  public val y: Long,
)
