package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class WorkflowLogEntryDto(
  public val at: String,
  public val id: String,
  public val lastStep: LastStep? = null,
  public val result: WorkflowResult,
  public val triggerDataId: String? = null,
) {
  @Serializable
  public data class LastStep(
    public val index: Long,
    public val method: String,
  )
}
