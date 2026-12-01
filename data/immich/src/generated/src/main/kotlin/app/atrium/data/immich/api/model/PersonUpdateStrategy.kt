package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class PersonUpdateStrategy {
  @SerialName("self")
  SELF,
  @SerialName("everyone")
  EVERYONE,
  ;

  public fun serialName(): String = PersonUpdateStrategy.serializer().descriptor.getElementName(this.ordinal)
}
