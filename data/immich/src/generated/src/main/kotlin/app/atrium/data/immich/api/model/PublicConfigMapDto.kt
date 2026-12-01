package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PublicConfigMapDto(
  public val darkStyle: String,
  public val enabled: Boolean,
  public val lightStyle: String,
)
