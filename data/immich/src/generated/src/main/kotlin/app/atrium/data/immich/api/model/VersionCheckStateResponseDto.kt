package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class VersionCheckStateResponseDto(
  public val checkedAt: String? = null,
  public val releaseVersion: String? = null,
)
