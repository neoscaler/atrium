package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetEditAction {
  @SerialName("crop")
  CROP,
  @SerialName("rotate")
  ROTATE,
  @SerialName("mirror")
  MIRROR,
  ;

  public fun serialName(): String = AssetEditAction.serializer().descriptor.getElementName(this.ordinal)
}
