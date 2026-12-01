package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetMediaStatus {
  @SerialName("created")
  CREATED,
  @SerialName("duplicate")
  DUPLICATE,
  ;

  public fun serialName(): String = AssetMediaStatus.serializer().descriptor.getElementName(this.ordinal)
}
