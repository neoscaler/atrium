package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class PluginTemplateResponseDto(
  public val description: String,
  public val key: String,
  public val steps: List<PluginTemplateStepResponseDto>,
  public val title: String,
  public val trigger: WorkflowTrigger,
  public val uiHints: List<String>,
)
