package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetJobName {
  @SerialName("refresh-faces")
  REFRESH_FACES,
  @SerialName("refresh-metadata")
  REFRESH_METADATA,
  @SerialName("regenerate-thumbnail")
  REGENERATE_THUMBNAIL,
  @SerialName("transcode-video")
  TRANSCODE_VIDEO,
  ;

  public fun serialName(): String = AssetJobName.serializer().descriptor.getElementName(this.ordinal)
}
