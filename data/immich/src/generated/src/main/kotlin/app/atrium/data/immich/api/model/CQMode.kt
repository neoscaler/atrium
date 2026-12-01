package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class CQMode {
  @SerialName("auto")
  AUTO,
  @SerialName("cqp")
  CQP,
  @SerialName("icq")
  ICQ,
  ;

  public fun serialName(): String = CQMode.serializer().descriptor.getElementName(this.ordinal)
}
