package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class UserAvatarColor {
  @SerialName("primary")
  PRIMARY,
  @SerialName("pink")
  PINK,
  @SerialName("red")
  RED,
  @SerialName("yellow")
  YELLOW,
  @SerialName("blue")
  BLUE,
  @SerialName("green")
  GREEN,
  @SerialName("purple")
  PURPLE,
  @SerialName("orange")
  ORANGE,
  @SerialName("gray")
  GRAY,
  @SerialName("amber")
  AMBER,
  ;

  public fun serialName(): String = UserAvatarColor.serializer().descriptor.getElementName(this.ordinal)
}
