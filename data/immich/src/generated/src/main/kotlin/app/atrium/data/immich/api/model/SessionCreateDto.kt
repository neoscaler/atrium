package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class SessionCreateDto(
  public val deviceOS: String? = null,
  public val deviceType: String? = null,
  public val duration: Long? = null,
)
