package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class EmailTemplate {
  @SerialName("test")
  TEST,
  @SerialName("welcome")
  WELCOME,
  @SerialName("reset-password")
  RESET_PASSWORD,
  @SerialName("album-invite")
  ALBUM_INVITE,
  @SerialName("album-update")
  ALBUM_UPDATE,
  ;

  public fun serialName(): String = EmailTemplate.serializer().descriptor.getElementName(this.ordinal)
}
