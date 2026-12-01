package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class BulkIdErrorReason {
  @SerialName("duplicate")
  DUPLICATE,
  @SerialName("no_permission")
  NO_PERMISSION,
  @SerialName("not_found")
  NOT_FOUND,
  @SerialName("unknown")
  UNKNOWN,
  @SerialName("validation")
  VALIDATION,
  ;

  public fun serialName(): String = BulkIdErrorReason.serializer().descriptor.getElementName(this.ordinal)
}
