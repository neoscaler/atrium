package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.UserConfigDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Int
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface ConfigUserClient {
  /**
   * Get the configuration with user visibility
   */
  public suspend fun getUserConfig(): GetUserConfigResponse

  /**
   * Get the default configuration with user visibility
   */
  public suspend fun getUserConfigDefaults(): GetUserConfigDefaultsResponse

  @Serializable
  public sealed class GetUserConfigResponse : OperationResponse<UserConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUserConfigResponseSuccess(
    override val body: UserConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserConfigResponse(),
      OperationResponseSuccess<UserConfigDto>

  @Serializable
  public data class GetUserConfigResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserConfigResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUserConfigDefaultsResponse : OperationResponse<UserConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUserConfigDefaultsResponseSuccess(
    override val body: UserConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserConfigDefaultsResponse(),
      OperationResponseSuccess<UserConfigDto>

  @Serializable
  public data class GetUserConfigDefaultsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserConfigDefaultsResponse(),
      OperationResponseUnknownFailure
}

public fun ConfigUserClient(configuration: ClientConfiguration = defaultClientConfiguration): ConfigUserClient = DefaultConfigUserClient(configuration)

public class DefaultConfigUserClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ConfigUserClient {
  override suspend fun getUserConfig(): ConfigUserClient.GetUserConfigResponse {
    try {
      val response = configuration.client.`get`("config") {
      }
      return when (response.status.value) {
        200 -> ConfigUserClient.GetUserConfigResponseSuccess(response.body<UserConfigDto>(), response.headers)
        else -> ConfigUserClient.GetUserConfigResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConfigUserClient.GetUserConfigResponseUnknownFailure(500)
    }
  }

  override suspend fun getUserConfigDefaults(): ConfigUserClient.GetUserConfigDefaultsResponse {
    try {
      val response = configuration.client.`get`("config/defaults") {
      }
      return when (response.status.value) {
        200 -> ConfigUserClient.GetUserConfigDefaultsResponseSuccess(response.body<UserConfigDto>(), response.headers)
        else -> ConfigUserClient.GetUserConfigDefaultsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConfigUserClient.GetUserConfigDefaultsResponseUnknownFailure(500)
    }
  }
}
