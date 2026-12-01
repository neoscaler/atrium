package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class IdFilterNullable(
  public val eq: String? = null,
  public val ne: String? = null,
)
