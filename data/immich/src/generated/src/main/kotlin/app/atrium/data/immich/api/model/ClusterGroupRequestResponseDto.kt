package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ClusterGroupRequestResponseDto(
  public val clusterGroupId: String,
  public val createdAt: String,
  public val id: String,
  public val userId: String,
)
