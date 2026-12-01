package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AlbumUserRole {
  @SerialName("editor")
  EDITOR,
  @SerialName("owner")
  OWNER,
  @SerialName("viewer")
  VIEWER,
  ;

  public fun serialName(): String = AlbumUserRole.serializer().descriptor.getElementName(this.ordinal)
}
