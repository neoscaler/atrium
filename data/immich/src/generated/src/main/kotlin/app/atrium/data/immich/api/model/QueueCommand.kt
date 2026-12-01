package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class QueueCommand {
  @SerialName("start")
  START,
  @SerialName("pause")
  PAUSE,
  @SerialName("resume")
  RESUME,
  @SerialName("empty")
  EMPTY,
  @SerialName("clear-failed")
  CLEAR_FAILED,
  ;

  public fun serialName(): String = QueueCommand.serializer().descriptor.getElementName(this.ordinal)
}
