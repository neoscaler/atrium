package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class MirrorAxis {
  @SerialName("horizontal")
  HORIZONTAL,
  @SerialName("vertical")
  VERTICAL,
  ;

  public fun serialName(): String = MirrorAxis.serializer().descriptor.getElementName(this.ordinal)
}
