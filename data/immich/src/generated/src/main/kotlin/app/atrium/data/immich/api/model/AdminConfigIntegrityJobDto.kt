package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigIntegrityJobDto(
  public val cronExpression: String,
  public val enabled: Boolean,
)
