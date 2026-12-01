package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetFileType {
  @SerialName("fullsize")
  FULLSIZE,
  @SerialName("preview")
  PREVIEW,
  @SerialName("thumbnail")
  THUMBNAIL,
  @SerialName("sidecar")
  SIDECAR,
  @SerialName("encoded_video")
  ENCODED_VIDEO,
  ;

  public fun serialName(): String = AssetFileType.serializer().descriptor.getElementName(this.ordinal)
}
