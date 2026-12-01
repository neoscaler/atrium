package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigMachineLearningDto(
  public val availabilityChecks: AdminConfigMachineLearningAvailabilityChecksDto,
  public val clip: AdminConfigClipDto,
  public val duplicateDetection: AdminConfigDuplicateDetectionDto,
  public val enabled: Boolean,
  public val facialRecognition: AdminConfigFacialRecognitionDto,
  public val ocr: AdminConfigOcrDto,
  public val urls: List<String>,
)
