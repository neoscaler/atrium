package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MetadataSearchDto(
  public val cursor: String? = null,
  public val filter: SearchFilter? = null,
  public val order: AssetOrder? = null,
  public val orderBy: SearchOrder? = null,
  public val size: Long? = 250,
  public val type: AssetTypeEnum? = null,
  public val visibility: AssetVisibility? = null,
  public val withExif: Boolean? = null,
  public val withPeople: Boolean? = null,
  public val withStacked: Boolean? = null,
)
