package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class MemoryType {
  @SerialName("on_this_day")
  ON_THIS_DAY,
  @SerialName("birthday")
  BIRTHDAY,
  ;

  public fun serialName(): String = MemoryType.serializer().descriptor.getElementName(this.ordinal)
}
