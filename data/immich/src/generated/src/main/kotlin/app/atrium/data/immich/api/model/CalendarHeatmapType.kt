package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class CalendarHeatmapType {
  @SerialName("Upload")
  UPLOAD,
  @SerialName("Taken")
  TAKEN,
  ;

  public fun serialName(): String = CalendarHeatmapType.serializer().descriptor.getElementName(this.ordinal)
}
