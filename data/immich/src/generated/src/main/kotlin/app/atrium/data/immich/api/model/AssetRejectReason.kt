package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetRejectReason {
  @SerialName("duplicate")
  DUPLICATE,
  @SerialName("unsupported-format")
  UNSUPPORTED_FORMAT,
  ;

  public fun serialName(): String = AssetRejectReason.serializer().descriptor.getElementName(this.ordinal)
}
