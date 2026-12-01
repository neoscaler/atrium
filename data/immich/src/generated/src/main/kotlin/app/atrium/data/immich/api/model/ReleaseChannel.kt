package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class ReleaseChannel {
  @SerialName("stable")
  STABLE,
  @SerialName("releaseCandidate")
  RELEASE_CANDIDATE,
  ;

  public fun serialName(): String = ReleaseChannel.serializer().descriptor.getElementName(this.ordinal)
}
