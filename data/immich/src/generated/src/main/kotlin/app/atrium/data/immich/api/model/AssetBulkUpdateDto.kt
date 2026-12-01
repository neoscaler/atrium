package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AssetBulkUpdateDto(
  public val dateTimeOriginal: String? = null,
  public val dateTimeRelative: Long? = null,
  public val description: String? = null,
  public val duplicateId: String? = null,
  public val ids: List<String>,
  public val isFavorite: Boolean? = null,
  public val latitude: Double? = null,
  public val longitude: Double? = null,
  public val rating: Long? = null,
  public val timeZone: String? = null,
  public val visibility: AssetVisibility? = null,
)
