package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ServerConfigDto(
  public val externalDomain: String,
  public val isInitialized: Boolean,
  public val isOnboarded: Boolean,
  public val loginPageMessage: String,
  public val maintenanceMode: Boolean,
  public val mapDarkStyleUrl: String,
  public val mapLightStyleUrl: String,
  public val minFaces: Long,
  public val oauthAccountManagementUrl: String? = "",
  public val oauthButtonText: String,
  public val publicUsers: Boolean,
  public val trashDays: Long,
  public val userDeleteDelay: Long,
)
