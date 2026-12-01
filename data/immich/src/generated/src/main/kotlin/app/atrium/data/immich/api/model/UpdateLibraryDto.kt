package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class UpdateLibraryDto(
  public val exclusionPatterns: List<String>? = null,
  public val importPaths: List<String>? = null,
  public val name: String? = null,
)
