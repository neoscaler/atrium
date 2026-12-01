package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AssetBulkDeleteDto(
  public val force: Boolean? = null,
  public val ids: List<String>,
)
