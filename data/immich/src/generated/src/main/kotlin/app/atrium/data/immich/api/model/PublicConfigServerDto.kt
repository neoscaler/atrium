package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PublicConfigServerDto(
  public val loginPageMessage: String,
)
