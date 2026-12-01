package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetOrder {
  @SerialName("asc")
  ASC,
  @SerialName("desc")
  DESC,
  ;

  public fun serialName(): String = AssetOrder.serializer().descriptor.getElementName(this.ordinal)
}
