package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class SearchOrder(
  public val direction: AssetOrder? = null,
  public val `field`: SearchOrderField? = null,
)
