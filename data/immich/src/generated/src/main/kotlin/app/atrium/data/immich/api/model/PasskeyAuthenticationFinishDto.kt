package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PasskeyAuthenticationFinishDto(
  public val response: Response,
) {
  @Serializable
  public data class Response(
    public val id: String,
    public val response: Response,
  ) {
    @Serializable
    public data class Response(
      public val userHandle: String? = null,
    )
  }
}
