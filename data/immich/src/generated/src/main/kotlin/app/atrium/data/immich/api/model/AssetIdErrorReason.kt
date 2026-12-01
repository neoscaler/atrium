package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetIdErrorReason {
  @SerialName("duplicate")
  DUPLICATE,
  @SerialName("no_permission")
  NO_PERMISSION,
  @SerialName("not_found")
  NOT_FOUND,
  ;

  public fun serialName(): String = AssetIdErrorReason.serializer().descriptor.getElementName(this.ordinal)
}
