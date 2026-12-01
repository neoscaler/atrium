package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class ImageFormat {
  @SerialName("jpeg")
  JPEG,
  @SerialName("jxl")
  JXL,
  @SerialName("webp")
  WEBP,
  ;

  public fun serialName(): String = ImageFormat.serializer().descriptor.getElementName(this.ordinal)
}
