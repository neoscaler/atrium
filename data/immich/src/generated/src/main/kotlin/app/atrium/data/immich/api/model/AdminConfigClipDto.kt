package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigClipDto(
  public val enabled: Boolean,
  public val modelName: String,
)
