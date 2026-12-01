package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetTypeEnum {
  @SerialName("IMAGE")
  IMAGE,
  @SerialName("VIDEO")
  VIDEO,
  @SerialName("AUDIO")
  AUDIO,
  @SerialName("OTHER")
  OTHER,
  ;

  public fun serialName(): String = AssetTypeEnum.serializer().descriptor.getElementName(this.ordinal)
}
