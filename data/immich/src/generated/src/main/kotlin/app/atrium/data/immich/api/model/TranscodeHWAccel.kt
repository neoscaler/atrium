package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class TranscodeHWAccel {
  @SerialName("nvenc")
  NVENC,
  @SerialName("qsv")
  QSV,
  @SerialName("vaapi")
  VAAPI,
  @SerialName("rkmpp")
  RKMPP,
  @SerialName("disabled")
  DISABLED,
  ;

  public fun serialName(): String = TranscodeHWAccel.serializer().descriptor.getElementName(this.ordinal)
}
