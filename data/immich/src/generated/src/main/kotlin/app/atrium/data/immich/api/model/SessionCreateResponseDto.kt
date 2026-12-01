package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class SessionCreateResponseDto(
  public val appVersion: String? = null,
  public val createdAt: String,
  public val current: Boolean,
  public val deviceOS: String? = null,
  public val deviceType: String? = null,
  public val expiresAt: String? = null,
  public val id: String,
  public val isPendingSyncReset: Boolean,
  public val token: String,
  public val updatedAt: String,
)
