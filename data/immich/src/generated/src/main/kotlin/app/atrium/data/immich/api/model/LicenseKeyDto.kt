package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class LicenseKeyDto(
  public val activationKey: String,
  public val licenseKey: String,
)
