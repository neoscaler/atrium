package app.atrium.`data`.immich.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class EnumFilterAssetType(
  public val eq: AssetTypeEnum? = null,
  public val `in`: List<AssetTypeEnum>? = null,
  public val ne: AssetTypeEnum? = null,
  public val notIn: List<AssetTypeEnum>? = null,
)
