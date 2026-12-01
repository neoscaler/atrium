package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class AssetOrderBy {
  @SerialName("takenAt")
  TAKEN_AT,
  @SerialName("createdAt")
  CREATED_AT,
  ;

  public fun serialName(): String = AssetOrderBy.serializer().descriptor.getElementName(this.ordinal)
}
