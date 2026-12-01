package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class PeopleDeleteDto(
  public val ids: List<String>,
  public val userId: String? = null,
)
