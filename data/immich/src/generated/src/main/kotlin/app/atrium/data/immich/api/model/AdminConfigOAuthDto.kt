package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigOAuthDto(
  public val accountManagementUrl: String? = "",
  public val allowInsecureRequests: Boolean,
  public val autoLaunch: Boolean,
  public val autoRegister: Boolean,
  public val buttonText: String,
  public val clientId: String,
  public val clientSecret: String,
  public val defaultStorageQuota: Long? = null,
  public val enabled: Boolean,
  public val endSessionEndpoint: String,
  public val issuerUrl: String,
  public val mobileOverrideEnabled: Boolean,
  public val mobileRedirectUri: String,
  public val profileSigningAlgorithm: String,
  public val prompt: String,
  public val roleClaim: String,
  public val scope: String,
  public val signingAlgorithm: String,
  public val storageLabelClaim: String,
  public val storageQuotaClaim: String,
  public val timeout: Long,
  public val tokenEndpointAuthMethod: OAuthTokenEndpointAuthMethod,
)
