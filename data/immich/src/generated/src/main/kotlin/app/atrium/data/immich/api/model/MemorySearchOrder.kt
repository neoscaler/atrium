package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class MemorySearchOrder {
  @SerialName("asc")
  ASC,
  @SerialName("desc")
  DESC,
  @SerialName("random")
  RANDOM,
  ;

  public fun serialName(): String = MemorySearchOrder.serializer().descriptor.getElementName(this.ordinal)
}
