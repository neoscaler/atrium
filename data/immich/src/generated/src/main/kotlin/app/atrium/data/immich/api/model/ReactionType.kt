package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class ReactionType {
  @SerialName("comment")
  COMMENT,
  @SerialName("like")
  LIKE,
  ;

  public fun serialName(): String = ReactionType.serializer().descriptor.getElementName(this.ordinal)
}
