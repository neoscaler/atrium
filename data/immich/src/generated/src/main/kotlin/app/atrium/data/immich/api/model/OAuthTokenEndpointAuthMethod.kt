package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class OAuthTokenEndpointAuthMethod {
  @SerialName("client_secret_post")
  CLIENT_SECRET_POST,
  @SerialName("client_secret_basic")
  CLIENT_SECRET_BASIC,
  ;

  public fun serialName(): String = OAuthTokenEndpointAuthMethod.serializer().descriptor.getElementName(this.ordinal)
}
