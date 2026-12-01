package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class SharedLinkType {
  @SerialName("ALBUM")
  ALBUM,
  @SerialName("INDIVIDUAL")
  INDIVIDUAL,
  ;

  public fun serialName(): String = SharedLinkType.serializer().descriptor.getElementName(this.ordinal)
}
