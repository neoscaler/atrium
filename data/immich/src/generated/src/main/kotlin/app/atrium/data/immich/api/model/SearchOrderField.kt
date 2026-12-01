package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class SearchOrderField {
  @SerialName("fileCreatedAt")
  FILE_CREATED_AT,
  @SerialName("localDateTime")
  LOCAL_DATE_TIME,
  @SerialName("fileSizeInBytes")
  FILE_SIZE_IN_BYTES,
  @SerialName("rating")
  RATING,
  ;

  public fun serialName(): String = SearchOrderField.serializer().descriptor.getElementName(this.ordinal)
}
