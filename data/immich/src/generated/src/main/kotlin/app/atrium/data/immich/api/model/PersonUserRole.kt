package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class PersonUserRole {
  @SerialName("read")
  READ,
  @SerialName("write")
  WRITE,
  @SerialName("admin")
  ADMIN,
  ;

  public fun serialName(): String = PersonUserRole.serializer().descriptor.getElementName(this.ordinal)
}
