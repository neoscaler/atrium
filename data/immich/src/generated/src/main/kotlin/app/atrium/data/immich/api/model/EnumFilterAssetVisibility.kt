package app.atrium.`data`.immich.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class EnumFilterAssetVisibility(
  public val eq: AssetVisibility? = null,
  public val `in`: List<AssetVisibility>? = null,
  public val ne: AssetVisibility? = null,
  public val notIn: List<AssetVisibility>? = null,
)
