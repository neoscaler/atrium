package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class CropParameters(
  public val height: Long,
  public val width: Long,
  public val x: Long,
  public val y: Long,
)
