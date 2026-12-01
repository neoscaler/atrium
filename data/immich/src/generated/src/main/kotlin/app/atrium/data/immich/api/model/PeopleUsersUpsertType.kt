package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class PeopleUsersUpsertType {
  @SerialName("everyone")
  EVERYONE,
  ;

  public fun serialName(): String = PeopleUsersUpsertType.serializer().descriptor.getElementName(this.ordinal)
}
