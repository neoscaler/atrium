package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AssetJobsDto(
  public val assetIds: List<String>,
  public val name: AssetJobName,
)
