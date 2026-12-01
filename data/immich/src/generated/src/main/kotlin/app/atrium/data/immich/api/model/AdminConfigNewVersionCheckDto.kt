package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigNewVersionCheckDto(
  public val channel: ReleaseChannel,
  public val enabled: Boolean,
)
