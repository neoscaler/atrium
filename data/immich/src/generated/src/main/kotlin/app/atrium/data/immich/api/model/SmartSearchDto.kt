package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class SmartSearchDto(
  public val filter: SearchFilter? = null,
  public val language: String? = null,
  public val query: String? = null,
  public val queryAssetId: String? = null,
  public val size: Long? = 100,
  public val type: AssetTypeEnum? = null,
  public val visibility: AssetVisibility? = null,
  public val withExif: Boolean? = null,
)
