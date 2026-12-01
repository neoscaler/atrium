package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class ReactionLevel {
  @SerialName("album")
  ALBUM,
  @SerialName("asset")
  ASSET,
  ;

  public fun serialName(): String = ReactionLevel.serializer().descriptor.getElementName(this.ordinal)
}
