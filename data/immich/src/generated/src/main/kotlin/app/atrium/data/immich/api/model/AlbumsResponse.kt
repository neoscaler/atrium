package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class AlbumsResponse(
  public val defaultAssetOrder: AssetOrder,
)
