package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class WorkflowResponseDto(
  public val createdAt: String,
  public val description: String? = null,
  public val enabled: Boolean,
  public val id: String,
  public val logging: Boolean,
  public val name: String? = null,
  public val steps: List<WorkflowStepDto>,
  public val trigger: WorkflowTrigger,
  public val updatedAt: String,
)
