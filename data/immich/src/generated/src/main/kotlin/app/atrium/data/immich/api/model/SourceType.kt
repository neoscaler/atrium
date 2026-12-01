package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class SourceType {
  @SerialName("machine-learning")
  MACHINE_LEARNING,
  @SerialName("exif")
  EXIF,
  @SerialName("manual")
  MANUAL,
  ;

  public fun serialName(): String = SourceType.serializer().descriptor.getElementName(this.ordinal)
}
