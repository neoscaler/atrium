package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AudioCodec {
  @SerialName("mp3")
  MP3,
  @SerialName("aac")
  AAC,
  @SerialName("opus")
  OPUS,
  @SerialName("pcm_s16le")
  PCM_S16LE,
  ;

  public fun serialName(): String = AudioCodec.serializer().descriptor.getElementName(this.ordinal)
}
