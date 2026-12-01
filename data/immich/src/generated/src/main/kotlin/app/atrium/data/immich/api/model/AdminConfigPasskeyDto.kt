package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigPasskeyDto(
  public val additionalDomains: List<String>,
  public val domain: String? = null,
  public val enabled: Boolean,
)
