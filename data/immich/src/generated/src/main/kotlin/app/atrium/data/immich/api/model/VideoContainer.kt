package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class VideoContainer {
  @SerialName("mov")
  MOV,
  @SerialName("mp4")
  MP4,
  @SerialName("ogg")
  OGG,
  @SerialName("webm")
  WEBM,
  ;

  public fun serialName(): String = VideoContainer.serializer().descriptor.getElementName(this.ordinal)
}
