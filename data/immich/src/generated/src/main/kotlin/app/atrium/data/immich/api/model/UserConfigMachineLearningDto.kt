package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class UserConfigMachineLearningDto(
  public val clip: UserConfigClipDto,
  public val duplicateDetection: UserConfigDuplicateDetectionDto,
  public val enabled: Boolean,
  public val facialRecognition: UserConfigFacialRecognitionDto,
  public val ocr: UserConfigOcrDto,
)
