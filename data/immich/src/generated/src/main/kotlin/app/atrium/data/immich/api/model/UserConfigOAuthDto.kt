package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class UserConfigOAuthDto(
  public val accountManagementUrl: String? = "",
  public val autoLaunch: Boolean,
  public val buttonText: String,
  public val enabled: Boolean,
)
