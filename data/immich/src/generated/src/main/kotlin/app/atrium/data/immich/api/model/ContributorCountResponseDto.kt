package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ContributorCountResponseDto(
  public val assetCount: Long,
  public val userId: String,
)
