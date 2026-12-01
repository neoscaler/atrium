package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class OAuthBackchannelLogoutDto(
  @SerialName("logout_token")
  public val logoutToken: String,
)
