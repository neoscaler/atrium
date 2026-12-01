package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class Colorspace {
  @SerialName("srgb")
  SRGB,
  @SerialName("p3")
  P3,
  ;

  public fun serialName(): String = Colorspace.serializer().descriptor.getElementName(this.ordinal)
}
