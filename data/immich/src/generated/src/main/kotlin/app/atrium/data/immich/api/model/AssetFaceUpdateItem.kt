package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AssetFaceUpdateItem(
  public val assetId: String,
  public val personId: String,
  public val userId: String? = null,
)
