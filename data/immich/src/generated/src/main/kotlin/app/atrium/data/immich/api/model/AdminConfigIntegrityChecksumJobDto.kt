package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigIntegrityChecksumJobDto(
  public val cronExpression: String,
  public val enabled: Boolean,
  public val percentageLimit: Double,
  public val timeLimit: Long,
)
