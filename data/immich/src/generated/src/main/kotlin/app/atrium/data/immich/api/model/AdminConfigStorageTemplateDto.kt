package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigStorageTemplateDto(
  public val enabled: Boolean,
  public val hashVerificationEnabled: Boolean,
  public val template: String,
)
