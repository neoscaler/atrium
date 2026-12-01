package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class StorageTemplatePresetDto(
  public val preview: String,
  public val template: String,
)
