package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigOcrDto(
  public val enabled: Boolean,
  public val maxResolution: Long,
  public val minDetectionScore: Double,
  public val minRecognitionScore: Double,
  public val modelName: String,
)
