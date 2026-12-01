package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigGeneratedImageDto(
  public val effort: ImageEffort,
  public val format: ImageFormat,
  public val progressive: Boolean? = null,
  public val quality: Long,
  public val size: Long,
)
