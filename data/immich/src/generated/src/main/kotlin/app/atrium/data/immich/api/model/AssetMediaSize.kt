package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetMediaSize {
  @SerialName("fullsize")
  FULLSIZE,
  @SerialName("preview")
  PREVIEW,
  @SerialName("thumbnail")
  THUMBNAIL,
  ;

  public fun serialName(): String = AssetMediaSize.serializer().descriptor.getElementName(this.ordinal)
}
