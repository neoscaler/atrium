package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.Map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class NotificationDto(
  public val createdAt: String,
  public val `data`: Map<String, JsonElement>? = null,
  public val description: String? = null,
  public val id: String,
  public val level: NotificationLevel,
  public val readAt: String? = null,
  public val title: String,
  public val type: NotificationType,
)
