package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class PluginMethodResponseDto(
  public val description: String,
  public val hostFunctions: Boolean,
  public val key: String,
  public val name: String,
  public val schema: JsonElement? = null,
  public val title: String,
  public val types: List<WorkflowType>,
  public val uiHints: List<String>,
)
