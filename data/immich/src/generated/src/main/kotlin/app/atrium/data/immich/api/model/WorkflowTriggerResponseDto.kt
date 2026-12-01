package app.atrium.`data`.immich.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class WorkflowTriggerResponseDto(
  public val trigger: WorkflowTrigger,
  public val types: List<WorkflowType>,
)
