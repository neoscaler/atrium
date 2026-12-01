package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class ApiKeyUpdateDto(
  public val name: String? = null,
  public val permissions: List<Permission>? = null,
)
