package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class AlbumsUpdate(
  public val defaultAssetOrder: AssetOrder? = null,
)
