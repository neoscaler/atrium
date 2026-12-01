package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class UserConfigFacialRecognitionDto(
  public val enabled: Boolean,
  public val minFaces: Long,
)
