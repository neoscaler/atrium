package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class StorageFolder {
  @SerialName("encoded-video")
  ENCODED_VIDEO,
  @SerialName("library")
  LIBRARY,
  @SerialName("upload")
  UPLOAD,
  @SerialName("profile")
  PROFILE,
  @SerialName("thumbs")
  THUMBS,
  @SerialName("backups")
  BACKUPS,
  ;

  public fun serialName(): String = StorageFolder.serializer().descriptor.getElementName(this.ordinal)
}
