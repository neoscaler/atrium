package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class StatisticsSearchDto(
  public val filter: SearchFilter? = null,
  public val type: AssetTypeEnum? = null,
  public val visibility: AssetVisibility? = null,
)
