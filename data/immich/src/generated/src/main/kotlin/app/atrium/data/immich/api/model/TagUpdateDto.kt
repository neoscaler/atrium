package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class TagUpdateDto(
  public val color: String? = null,
  public val name: String? = null,
)
