package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class QueueJobStatus {
  @SerialName("active")
  ACTIVE,
  @SerialName("failed")
  FAILED,
  @SerialName("completed")
  COMPLETED,
  @SerialName("delayed")
  DELAYED,
  @SerialName("waiting")
  WAITING,
  ;

  public fun serialName(): String = QueueJobStatus.serializer().descriptor.getElementName(this.ordinal)
}
