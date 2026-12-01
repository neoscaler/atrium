package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.ServerVersionResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Int
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface ServerClient {
  /**
   * Get server version
   */
  public suspend fun getServerVersion(): GetServerVersionResponse

  @Serializable
  public sealed class GetServerVersionResponse : OperationResponse<ServerVersionResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetServerVersionResponseSuccess(
    override val body: ServerVersionResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerVersionResponse(),
      OperationResponseSuccess<ServerVersionResponseDto>

  @Serializable
  public data class GetServerVersionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerVersionResponse(),
      OperationResponseUnknownFailure
}

public fun ServerClient(configuration: ClientConfiguration = defaultClientConfiguration): ServerClient = DefaultServerClient(configuration)

public class DefaultServerClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ServerClient {
  override suspend fun getServerVersion(): ServerClient.GetServerVersionResponse {
    try {
      val response = configuration.client.`get`("server/version") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetServerVersionResponseSuccess(response.body<ServerVersionResponseDto>(), response.headers)
        else -> ServerClient.GetServerVersionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetServerVersionResponseUnknownFailure(500)
    }
  }
}
