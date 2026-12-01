package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class UserStatus {
  @SerialName("active")
  ACTIVE,
  @SerialName("removing")
  REMOVING,
  @SerialName("deleted")
  DELETED,
  ;

  public fun serialName(): String = UserStatus.serializer().descriptor.getElementName(this.ordinal)
}
