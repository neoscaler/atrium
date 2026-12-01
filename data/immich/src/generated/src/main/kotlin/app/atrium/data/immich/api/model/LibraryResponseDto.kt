package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class LibraryResponseDto(
  public val assetCount: Long,
  public val createdAt: String,
  public val exclusionPatterns: List<String>,
  public val id: String,
  public val importPaths: List<String>,
  public val name: String,
  public val ownerId: String,
  public val refreshedAt: String? = null,
  public val updatedAt: String,
)
