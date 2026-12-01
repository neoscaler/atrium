package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetVisibility {
  @SerialName("archive")
  ARCHIVE,
  @SerialName("timeline")
  TIMELINE,
  @SerialName("hidden")
  HIDDEN,
  @SerialName("locked")
  LOCKED,
  ;

  public fun serialName(): String = AssetVisibility.serializer().descriptor.getElementName(this.ordinal)
}
