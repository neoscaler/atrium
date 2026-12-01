package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import io.ktor.client.request.post
import io.ktor.http.Headers
import kotlin.Int
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface AuthenticationAdminClient {
  /**
   * Unlink all OAuth accounts
   */
  public suspend fun unlinkAllOAuthAccountsAdmin(): UnlinkAllOAuthAccountsAdminResponse

  @Serializable
  public sealed class UnlinkAllOAuthAccountsAdminResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UnlinkAllOAuthAccountsAdminResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UnlinkAllOAuthAccountsAdminResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UnlinkAllOAuthAccountsAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UnlinkAllOAuthAccountsAdminResponse(),
      OperationResponseUnknownFailure
}

public fun AuthenticationAdminClient(configuration: ClientConfiguration = defaultClientConfiguration): AuthenticationAdminClient = DefaultAuthenticationAdminClient(configuration)

public class DefaultAuthenticationAdminClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AuthenticationAdminClient {
  override suspend fun unlinkAllOAuthAccountsAdmin(): AuthenticationAdminClient.UnlinkAllOAuthAccountsAdminResponse {
    try {
      val response = configuration.client.post("admin/auth/unlink-all") {
      }
      return when (response.status.value) {
        204 -> AuthenticationAdminClient.UnlinkAllOAuthAccountsAdminResponseSuccess(response.headers)
        else -> AuthenticationAdminClient.UnlinkAllOAuthAccountsAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationAdminClient.UnlinkAllOAuthAccountsAdminResponseUnknownFailure(500)
    }
  }
}
