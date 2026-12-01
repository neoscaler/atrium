package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class VideoCodec {
  @SerialName("h264")
  H264,
  @SerialName("hevc")
  HEVC,
  @SerialName("vp9")
  VP9,
  @SerialName("av1")
  AV1,
  ;

  public fun serialName(): String = VideoCodec.serializer().descriptor.getElementName(this.ordinal)
}
