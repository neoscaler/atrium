package app.atrium.`data`.immich.api.model

import kotlin.Double
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AssetOcrResponseDto(
  public val assetId: String,
  public val boxScore: Double,
  public val id: String,
  public val text: String,
  public val textScore: Double,
  public val x1: Double,
  public val x2: Double,
  public val x3: Double,
  public val x4: Double,
  public val y1: Double,
  public val y2: Double,
  public val y3: Double,
  public val y4: Double,
)
