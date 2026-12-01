package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigFacialRecognitionDto(
  public val enabled: Boolean,
  public val maxDistance: Double,
  public val minFaces: Long,
  public val minScore: Double,
  public val modelName: String,
)
