package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigJobSettingsDto(
  public val concurrency: Long,
)
