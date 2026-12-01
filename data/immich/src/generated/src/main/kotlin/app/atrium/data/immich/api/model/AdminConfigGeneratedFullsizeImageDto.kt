package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigGeneratedFullsizeImageDto(
  public val effort: ImageEffort,
  public val enabled: Boolean,
  public val format: ImageFormat,
  public val progressive: Boolean? = null,
  public val quality: Long,
)
