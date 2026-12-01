package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class NotificationUpdateDto(
  public val readAt: String? = null,
)
