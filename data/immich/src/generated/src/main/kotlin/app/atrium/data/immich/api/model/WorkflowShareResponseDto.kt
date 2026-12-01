package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class WorkflowShareResponseDto(
  public val description: String? = null,
  public val name: String? = null,
  public val steps: List<WorkflowShareStepDto>,
  public val trigger: WorkflowTrigger,
)
