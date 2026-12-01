package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class TranscodePolicy {
  @SerialName("all")
  ALL,
  @SerialName("optimal")
  OPTIMAL,
  @SerialName("bitrate")
  BITRATE,
  @SerialName("required")
  REQUIRED,
  @SerialName("disabled")
  DISABLED,
  ;

  public fun serialName(): String = TranscodePolicy.serializer().descriptor.getElementName(this.ordinal)
}
