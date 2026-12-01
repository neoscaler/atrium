package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class WorkflowResult {
  @SerialName("completed")
  COMPLETED,
  @SerialName("halted")
  HALTED,
  @SerialName("error")
  ERROR,
  ;

  public fun serialName(): String = WorkflowResult.serializer().descriptor.getElementName(this.ordinal)
}
