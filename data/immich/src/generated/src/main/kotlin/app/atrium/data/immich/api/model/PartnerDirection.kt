package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class PartnerDirection {
  @SerialName("shared-by")
  SHARED_BY,
  @SerialName("shared-with")
  SHARED_WITH,
  ;

  public fun serialName(): String = PartnerDirection.serializer().descriptor.getElementName(this.ordinal)
}
