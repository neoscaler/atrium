package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.ValidateAccessTokenResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.http.Headers
import kotlin.Int
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface AuthenticationClient {
  /**
   * Validate access token
   */
  public suspend fun validateAccessToken(): ValidateAccessTokenResponse

  @Serializable
  public sealed class ValidateAccessTokenResponse : OperationResponse<ValidateAccessTokenResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ValidateAccessTokenResponseSuccess(
    override val body: ValidateAccessTokenResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ValidateAccessTokenResponse(),
      OperationResponseSuccess<ValidateAccessTokenResponseDto>

  @Serializable
  public data class ValidateAccessTokenResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ValidateAccessTokenResponse(),
      OperationResponseUnknownFailure
}

public fun AuthenticationClient(configuration: ClientConfiguration = defaultClientConfiguration): AuthenticationClient = DefaultAuthenticationClient(configuration)

public class DefaultAuthenticationClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AuthenticationClient {
  override suspend fun validateAccessToken(): AuthenticationClient.ValidateAccessTokenResponse {
    try {
      val response = configuration.client.post("auth/validateToken") {
      }
      return when (response.status.value) {
        200 -> AuthenticationClient.ValidateAccessTokenResponseSuccess(response.body<ValidateAccessTokenResponseDto>(), response.headers)
        else -> AuthenticationClient.ValidateAccessTokenResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.ValidateAccessTokenResponseUnknownFailure(500)
    }
  }
}
