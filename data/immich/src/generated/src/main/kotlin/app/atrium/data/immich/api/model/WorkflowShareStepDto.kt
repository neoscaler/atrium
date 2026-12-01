package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class WorkflowShareStepDto(
  public val config: JsonElement,
  public val enabled: Boolean? = null,
  public val method: String,
)
