package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class UserUpdateMeDto(
  public val avatarColor: JsonElement? = null,
  public val email: String? = null,
  public val name: String? = null,
)
