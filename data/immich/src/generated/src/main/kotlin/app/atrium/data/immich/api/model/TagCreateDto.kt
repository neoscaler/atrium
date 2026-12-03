package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class TagCreateDto(
  public val color: String? = null,
  public val name: String,
  public val parentId: String? = null,
)
