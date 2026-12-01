package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetUploadAction {
  @SerialName("accept")
  ACCEPT,
  @SerialName("reject")
  REJECT,
  ;

  public fun serialName(): String = AssetUploadAction.serializer().descriptor.getElementName(this.ordinal)
}
