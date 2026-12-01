package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class IntegrityReport {
  @SerialName("untracked_file")
  UNTRACKED_FILE,
  @SerialName("missing_file")
  MISSING_FILE,
  @SerialName("checksum_mismatch")
  CHECKSUM_MISMATCH,
  ;

  public fun serialName(): String = IntegrityReport.serializer().descriptor.getElementName(this.ordinal)
}
