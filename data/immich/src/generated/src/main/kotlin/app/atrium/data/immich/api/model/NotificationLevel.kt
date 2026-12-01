package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class NotificationLevel {
  @SerialName("success")
  SUCCESS,
  @SerialName("error")
  ERROR,
  @SerialName("warning")
  WARNING,
  @SerialName("info")
  INFO,
  ;

  public fun serialName(): String = NotificationLevel.serializer().descriptor.getElementName(this.ordinal)
}
