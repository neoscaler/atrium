package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AdminConfigDto
import app.atrium.`data`.immich.api.model.SystemConfigTemplateStorageOptionDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface SystemConfigClient {
  /**
   * Get system configuration
   */
  public suspend fun getConfig(): GetConfigResponse

  /**
   * Update system configuration
   */
  public suspend fun updateConfig(request: AdminConfigDto): UpdateConfigResponse

  /**
   * Get system configuration defaults
   */
  public suspend fun getConfigDefaults(): GetConfigDefaultsResponse

  /**
   * Get storage template options
   */
  public suspend fun getStorageTemplateOptions(): GetStorageTemplateOptionsResponse

  @Serializable
  public sealed class GetConfigResponse : OperationResponse<AdminConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetConfigResponseSuccess(
    override val body: AdminConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConfigResponse(),
      OperationResponseSuccess<AdminConfigDto>

  @Serializable
  public data class GetConfigResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConfigResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateConfigResponse : OperationResponse<AdminConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateConfigResponseSuccess(
    override val body: AdminConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateConfigResponse(),
      OperationResponseSuccess<AdminConfigDto>

  @Serializable
  public data class UpdateConfigResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateConfigResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetConfigDefaultsResponse : OperationResponse<AdminConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetConfigDefaultsResponseSuccess(
    override val body: AdminConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConfigDefaultsResponse(),
      OperationResponseSuccess<AdminConfigDto>

  @Serializable
  public data class GetConfigDefaultsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConfigDefaultsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetStorageTemplateOptionsResponse : OperationResponse<SystemConfigTemplateStorageOptionDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetStorageTemplateOptionsResponseSuccess(
    override val body: SystemConfigTemplateStorageOptionDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStorageTemplateOptionsResponse(),
      OperationResponseSuccess<SystemConfigTemplateStorageOptionDto>

  @Serializable
  public data class GetStorageTemplateOptionsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStorageTemplateOptionsResponse(),
      OperationResponseUnknownFailure
}

public fun SystemConfigClient(configuration: ClientConfiguration = defaultClientConfiguration): SystemConfigClient = DefaultSystemConfigClient(configuration)

public class DefaultSystemConfigClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : SystemConfigClient {
  override suspend fun getConfig(): SystemConfigClient.GetConfigResponse {
    try {
      val response = configuration.client.`get`("system-config") {
      }
      return when (response.status.value) {
        200 -> SystemConfigClient.GetConfigResponseSuccess(response.body<AdminConfigDto>(), response.headers)
        else -> SystemConfigClient.GetConfigResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SystemConfigClient.GetConfigResponseUnknownFailure(500)
    }
  }

  override suspend fun updateConfig(request: AdminConfigDto): SystemConfigClient.UpdateConfigResponse {
    try {
      val response = configuration.client.put("system-config") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> SystemConfigClient.UpdateConfigResponseSuccess(response.body<AdminConfigDto>(), response.headers)
        else -> SystemConfigClient.UpdateConfigResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SystemConfigClient.UpdateConfigResponseUnknownFailure(500)
    }
  }

  override suspend fun getConfigDefaults(): SystemConfigClient.GetConfigDefaultsResponse {
    try {
      val response = configuration.client.`get`("system-config/defaults") {
      }
      return when (response.status.value) {
        200 -> SystemConfigClient.GetConfigDefaultsResponseSuccess(response.body<AdminConfigDto>(), response.headers)
        else -> SystemConfigClient.GetConfigDefaultsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SystemConfigClient.GetConfigDefaultsResponseUnknownFailure(500)
    }
  }

  override suspend fun getStorageTemplateOptions(): SystemConfigClient.GetStorageTemplateOptionsResponse {
    try {
      val response = configuration.client.`get`("system-config/storage-template-options") {
      }
      return when (response.status.value) {
        200 -> SystemConfigClient.GetStorageTemplateOptionsResponseSuccess(response.body<SystemConfigTemplateStorageOptionDto>(), response.headers)
        else -> SystemConfigClient.GetStorageTemplateOptionsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SystemConfigClient.GetStorageTemplateOptionsResponseUnknownFailure(500)
    }
  }
}
