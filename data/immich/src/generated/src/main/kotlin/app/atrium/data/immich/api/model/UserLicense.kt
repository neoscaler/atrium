package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class UserLicense(
  public val activatedAt: String,
  public val activationKey: String,
  public val licenseKey: String,
)
