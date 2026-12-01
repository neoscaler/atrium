package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class PasskeyRegistrationFinishDto(
  public val name: String? = null,
  public val response: JsonElement,
)
