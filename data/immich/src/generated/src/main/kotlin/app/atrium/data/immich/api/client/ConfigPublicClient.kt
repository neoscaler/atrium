package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.PublicConfigDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Int
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface ConfigPublicClient {
  /**
   * Get the public configuration
   */
  public suspend fun getPublicConfig(): GetPublicConfigResponse

  /**
   * Get the public configuration defaults
   */
  public suspend fun getPublicConfigDefaults(): GetPublicConfigDefaultsResponse

  @Serializable
  public sealed class GetPublicConfigResponse : OperationResponse<PublicConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPublicConfigResponseSuccess(
    override val body: PublicConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPublicConfigResponse(),
      OperationResponseSuccess<PublicConfigDto>

  @Serializable
  public data class GetPublicConfigResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPublicConfigResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPublicConfigDefaultsResponse : OperationResponse<PublicConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPublicConfigDefaultsResponseSuccess(
    override val body: PublicConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPublicConfigDefaultsResponse(),
      OperationResponseSuccess<PublicConfigDto>

  @Serializable
  public data class GetPublicConfigDefaultsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPublicConfigDefaultsResponse(),
      OperationResponseUnknownFailure
}

public fun ConfigPublicClient(configuration: ClientConfiguration = defaultClientConfiguration): ConfigPublicClient = DefaultConfigPublicClient(configuration)

public class DefaultConfigPublicClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ConfigPublicClient {
  override suspend fun getPublicConfig(): ConfigPublicClient.GetPublicConfigResponse {
    try {
      val response = configuration.client.`get`("public/config") {
      }
      return when (response.status.value) {
        200 -> ConfigPublicClient.GetPublicConfigResponseSuccess(response.body<PublicConfigDto>(), response.headers)
        else -> ConfigPublicClient.GetPublicConfigResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConfigPublicClient.GetPublicConfigResponseUnknownFailure(500)
    }
  }

  override suspend fun getPublicConfigDefaults(): ConfigPublicClient.GetPublicConfigDefaultsResponse {
    try {
      val response = configuration.client.`get`("public/config/defaults") {
      }
      return when (response.status.value) {
        200 -> ConfigPublicClient.GetPublicConfigDefaultsResponseSuccess(response.body<PublicConfigDto>(), response.headers)
        else -> ConfigPublicClient.GetPublicConfigDefaultsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConfigPublicClient.GetPublicConfigDefaultsResponseUnknownFailure(500)
    }
  }
}
