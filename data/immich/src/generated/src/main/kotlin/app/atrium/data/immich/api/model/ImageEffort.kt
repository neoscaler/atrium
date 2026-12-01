package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class ImageEffort {
  @SerialName("low")
  LOW,
  @SerialName("medium")
  MEDIUM,
  @SerialName("high")
  HIGH,
  @SerialName("max")
  MAX,
  ;

  public fun serialName(): String = ImageEffort.serializer().descriptor.getElementName(this.ordinal)
}
