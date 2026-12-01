package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class TemplateResponseDto(
  public val html: String,
  public val name: String,
)
