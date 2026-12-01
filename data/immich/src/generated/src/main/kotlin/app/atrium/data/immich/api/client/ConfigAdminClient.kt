package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AdminConfigDto
import app.atrium.`data`.immich.api.model.StorageTemplateOptionsResponseDto
import app.atrium.`data`.immich.api.model.StorageTemplatePreviewDto
import app.atrium.`data`.immich.api.model.StorageTemplatePreviewResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface ConfigAdminClient {
  /**
   * Get the admin configuration
   */
  public suspend fun getAdminConfig(): GetAdminConfigResponse

  /**
   * Update the system configuration
   */
  public suspend fun updateAdminConfig(request: AdminConfigDto): UpdateAdminConfigResponse

  /**
   * Get the system configuration defaults
   */
  public suspend fun getAdminConfigDefaults(): GetAdminConfigDefaultsResponse

  /**
   * Get storage template options
   */
  public suspend fun getAdminStorageTemplateOptions(): GetAdminStorageTemplateOptionsResponse

  /**
   * Preview a storage template
   */
  public suspend fun previewStorageTemplate(request: StorageTemplatePreviewDto): PreviewStorageTemplateResponse

  @Serializable
  public sealed class GetAdminConfigResponse : OperationResponse<AdminConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAdminConfigResponseSuccess(
    override val body: AdminConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAdminConfigResponse(),
      OperationResponseSuccess<AdminConfigDto>

  @Serializable
  public data class GetAdminConfigResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAdminConfigResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateAdminConfigResponse : OperationResponse<AdminConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateAdminConfigResponseSuccess(
    override val body: AdminConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAdminConfigResponse(),
      OperationResponseSuccess<AdminConfigDto>

  @Serializable
  public data class UpdateAdminConfigResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAdminConfigResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAdminConfigDefaultsResponse : OperationResponse<AdminConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAdminConfigDefaultsResponseSuccess(
    override val body: AdminConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAdminConfigDefaultsResponse(),
      OperationResponseSuccess<AdminConfigDto>

  @Serializable
  public data class GetAdminConfigDefaultsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAdminConfigDefaultsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAdminStorageTemplateOptionsResponse : OperationResponse<StorageTemplateOptionsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAdminStorageTemplateOptionsResponseSuccess(
    override val body: StorageTemplateOptionsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAdminStorageTemplateOptionsResponse(),
      OperationResponseSuccess<StorageTemplateOptionsResponseDto>

  @Serializable
  public data class GetAdminStorageTemplateOptionsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAdminStorageTemplateOptionsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class PreviewStorageTemplateResponse : OperationResponse<StorageTemplatePreviewResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PreviewStorageTemplateResponseSuccess(
    override val body: StorageTemplatePreviewResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PreviewStorageTemplateResponse(),
      OperationResponseSuccess<StorageTemplatePreviewResponseDto>

  @Serializable
  public data class PreviewStorageTemplateResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PreviewStorageTemplateResponse(),
      OperationResponseUnknownFailure
}

public fun ConfigAdminClient(configuration: ClientConfiguration = defaultClientConfiguration): ConfigAdminClient = DefaultConfigAdminClient(configuration)

public class DefaultConfigAdminClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ConfigAdminClient {
  override suspend fun getAdminConfig(): ConfigAdminClient.GetAdminConfigResponse {
    try {
      val response = configuration.client.`get`("admin/config") {
      }
      return when (response.status.value) {
        200 -> ConfigAdminClient.GetAdminConfigResponseSuccess(response.body<AdminConfigDto>(), response.headers)
        else -> ConfigAdminClient.GetAdminConfigResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConfigAdminClient.GetAdminConfigResponseUnknownFailure(500)
    }
  }

  override suspend fun updateAdminConfig(request: AdminConfigDto): ConfigAdminClient.UpdateAdminConfigResponse {
    try {
      val response = configuration.client.put("admin/config") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ConfigAdminClient.UpdateAdminConfigResponseSuccess(response.body<AdminConfigDto>(), response.headers)
        else -> ConfigAdminClient.UpdateAdminConfigResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConfigAdminClient.UpdateAdminConfigResponseUnknownFailure(500)
    }
  }

  override suspend fun getAdminConfigDefaults(): ConfigAdminClient.GetAdminConfigDefaultsResponse {
    try {
      val response = configuration.client.`get`("admin/config/defaults") {
      }
      return when (response.status.value) {
        200 -> ConfigAdminClient.GetAdminConfigDefaultsResponseSuccess(response.body<AdminConfigDto>(), response.headers)
        else -> ConfigAdminClient.GetAdminConfigDefaultsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConfigAdminClient.GetAdminConfigDefaultsResponseUnknownFailure(500)
    }
  }

  override suspend fun getAdminStorageTemplateOptions(): ConfigAdminClient.GetAdminStorageTemplateOptionsResponse {
    try {
      val response = configuration.client.`get`("admin/config/storage-template") {
      }
      return when (response.status.value) {
        200 -> ConfigAdminClient.GetAdminStorageTemplateOptionsResponseSuccess(response.body<StorageTemplateOptionsResponseDto>(), response.headers)
        else -> ConfigAdminClient.GetAdminStorageTemplateOptionsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConfigAdminClient.GetAdminStorageTemplateOptionsResponseUnknownFailure(500)
    }
  }

  override suspend fun previewStorageTemplate(request: StorageTemplatePreviewDto): ConfigAdminClient.PreviewStorageTemplateResponse {
    try {
      val response = configuration.client.post("admin/config/storage-template/preview") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ConfigAdminClient.PreviewStorageTemplateResponseSuccess(response.body<StorageTemplatePreviewResponseDto>(), response.headers)
        else -> ConfigAdminClient.PreviewStorageTemplateResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConfigAdminClient.PreviewStorageTemplateResponseUnknownFailure(500)
    }
  }
}
