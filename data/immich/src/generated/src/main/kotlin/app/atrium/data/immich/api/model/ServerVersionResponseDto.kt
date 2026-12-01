package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class ServerVersionResponseDto(
  public val featureLevel: Long,
  public val major: Long,
  public val minor: Long,
  public val patch: Long,
  public val prerelease: Long? = null,
)
