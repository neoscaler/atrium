package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class StorageTemplateOptionsResponseDto(
  public val dayOptions: List<String>,
  public val hourOptions: List<String>,
  public val minuteOptions: List<String>,
  public val monthOptions: List<String>,
  public val presets: List<StorageTemplatePresetDto>,
  public val secondOptions: List<String>,
  public val weekOptions: List<String>,
  public val yearOptions: List<String>,
)
