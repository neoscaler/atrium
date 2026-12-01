package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ActivityCreateDto(
  public val albumId: String,
  public val assetId: String? = null,
  public val comment: String? = null,
  public val type: ReactionType,
)
