package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.Map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class NotificationCreateDto(
  public val `data`: Map<String, JsonElement>? = null,
  public val description: String? = null,
  public val level: NotificationLevel? = null,
  public val readAt: String? = null,
  public val title: String,
  public val type: NotificationType? = null,
  public val userId: String,
)
