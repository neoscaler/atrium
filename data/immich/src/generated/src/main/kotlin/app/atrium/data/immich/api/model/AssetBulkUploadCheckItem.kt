package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AssetBulkUploadCheckItem(
  public val checksum: String,
  public val id: String,
)
