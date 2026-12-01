package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class IntegrityReportSummaryResponseDto(
  @SerialName("checksum_mismatch")
  public val checksumMismatch: Long,
  @SerialName("missing_file")
  public val missingFile: Long,
  @SerialName("untracked_file")
  public val untrackedFile: Long,
)
