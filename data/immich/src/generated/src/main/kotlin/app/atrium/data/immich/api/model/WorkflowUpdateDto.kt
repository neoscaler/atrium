package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class WorkflowUpdateDto(
  public val description: String? = null,
  public val enabled: Boolean? = null,
  public val logging: Boolean? = null,
  public val name: String? = null,
  public val steps: List<WorkflowStepDto>? = null,
  public val trigger: WorkflowTrigger? = null,
)
