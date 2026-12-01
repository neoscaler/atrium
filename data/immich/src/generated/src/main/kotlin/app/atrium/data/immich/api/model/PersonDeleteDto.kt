package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PersonDeleteDto(
  public val userId: String? = null,
)
