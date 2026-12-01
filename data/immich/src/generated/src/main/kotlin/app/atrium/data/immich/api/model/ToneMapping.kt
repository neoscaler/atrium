package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class ToneMapping {
  @SerialName("hable")
  HABLE,
  @SerialName("mobius")
  MOBIUS,
  @SerialName("reinhard")
  REINHARD,
  @SerialName("disabled")
  DISABLED,
  ;

  public fun serialName(): String = ToneMapping.serializer().descriptor.getElementName(this.ordinal)
}
