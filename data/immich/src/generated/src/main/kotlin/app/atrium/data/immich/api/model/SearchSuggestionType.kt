package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class SearchSuggestionType {
  @SerialName("country")
  COUNTRY,
  @SerialName("state")
  STATE,
  @SerialName("city")
  CITY,
  @SerialName("camera-make")
  CAMERA_MAKE,
  @SerialName("camera-model")
  CAMERA_MODEL,
  @SerialName("camera-lens-model")
  CAMERA_LENS_MODEL,
  ;

  public fun serialName(): String = SearchSuggestionType.serializer().descriptor.getElementName(this.ordinal)
}
