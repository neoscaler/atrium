package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.ApiKeyCreateDto
import app.atrium.`data`.immich.api.model.ApiKeyCreateResponseDto
import app.atrium.`data`.immich.api.model.ApiKeyResponseDto
import app.atrium.`data`.immich.api.model.ApiKeyUpdateDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface APIKeysClient {
  /**
   * List all API keys
   */
  public suspend fun getApiKeys(): GetApiKeysResponse

  /**
   * Create an API key
   */
  public suspend fun createApiKey(request: ApiKeyCreateDto): CreateApiKeyResponse

  /**
   * Retrieve the current API key
   */
  public suspend fun getMyApiKey(): GetMyApiKeyResponse

  /**
   * Retrieve an API key
   */
  public suspend fun getApiKey(id: String): GetApiKeyResponse

  /**
   * Update an API key
   */
  public suspend fun updateApiKey(request: ApiKeyUpdateDto, id: String): UpdateApiKeyResponse

  /**
   * Delete an API key
   */
  public suspend fun deleteApiKey(id: String): DeleteApiKeyResponse

  /**
   * Rotate an API key
   */
  public suspend fun rotateApiKey(id: String): RotateApiKeyResponse

  @Serializable
  public sealed class GetApiKeysResponse : OperationResponse<List<ApiKeyResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetApiKeysResponseSuccess(
    override val body: List<ApiKeyResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetApiKeysResponse(),
      OperationResponseSuccess<List<ApiKeyResponseDto>>

  @Serializable
  public data class GetApiKeysResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetApiKeysResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateApiKeyResponse : OperationResponse<ApiKeyCreateResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateApiKeyResponseSuccess(
    override val body: ApiKeyCreateResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateApiKeyResponse(),
      OperationResponseSuccess<ApiKeyCreateResponseDto>

  @Serializable
  public data class CreateApiKeyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateApiKeyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMyApiKeyResponse : OperationResponse<ApiKeyResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMyApiKeyResponseSuccess(
    override val body: ApiKeyResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMyApiKeyResponse(),
      OperationResponseSuccess<ApiKeyResponseDto>

  @Serializable
  public data class GetMyApiKeyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMyApiKeyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetApiKeyResponse : OperationResponse<ApiKeyResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetApiKeyResponseSuccess(
    override val body: ApiKeyResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetApiKeyResponse(),
      OperationResponseSuccess<ApiKeyResponseDto>

  @Serializable
  public data class GetApiKeyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetApiKeyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateApiKeyResponse : OperationResponse<ApiKeyResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateApiKeyResponseSuccess(
    override val body: ApiKeyResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateApiKeyResponse(),
      OperationResponseSuccess<ApiKeyResponseDto>

  @Serializable
  public data class UpdateApiKeyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateApiKeyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteApiKeyResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteApiKeyResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteApiKeyResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteApiKeyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteApiKeyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RotateApiKeyResponse : OperationResponse<ApiKeyCreateResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RotateApiKeyResponseSuccess(
    override val body: ApiKeyCreateResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RotateApiKeyResponse(),
      OperationResponseSuccess<ApiKeyCreateResponseDto>

  @Serializable
  public data class RotateApiKeyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RotateApiKeyResponse(),
      OperationResponseUnknownFailure
}

public fun APIKeysClient(configuration: ClientConfiguration = defaultClientConfiguration): APIKeysClient = DefaultAPIKeysClient(configuration)

public class DefaultAPIKeysClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : APIKeysClient {
  override suspend fun getApiKeys(): APIKeysClient.GetApiKeysResponse {
    try {
      val response = configuration.client.`get`("api-keys") {
      }
      return when (response.status.value) {
        200 -> APIKeysClient.GetApiKeysResponseSuccess(response.body<List<ApiKeyResponseDto>>(), response.headers)
        else -> APIKeysClient.GetApiKeysResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return APIKeysClient.GetApiKeysResponseUnknownFailure(500)
    }
  }

  override suspend fun createApiKey(request: ApiKeyCreateDto): APIKeysClient.CreateApiKeyResponse {
    try {
      val response = configuration.client.post("api-keys") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> APIKeysClient.CreateApiKeyResponseSuccess(response.body<ApiKeyCreateResponseDto>(), response.headers)
        else -> APIKeysClient.CreateApiKeyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return APIKeysClient.CreateApiKeyResponseUnknownFailure(500)
    }
  }

  override suspend fun getMyApiKey(): APIKeysClient.GetMyApiKeyResponse {
    try {
      val response = configuration.client.`get`("api-keys/me") {
      }
      return when (response.status.value) {
        200 -> APIKeysClient.GetMyApiKeyResponseSuccess(response.body<ApiKeyResponseDto>(), response.headers)
        else -> APIKeysClient.GetMyApiKeyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return APIKeysClient.GetMyApiKeyResponseUnknownFailure(500)
    }
  }

  override suspend fun getApiKey(id: String): APIKeysClient.GetApiKeyResponse {
    try {
      val response = configuration.client.`get`("api-keys/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> APIKeysClient.GetApiKeyResponseSuccess(response.body<ApiKeyResponseDto>(), response.headers)
        else -> APIKeysClient.GetApiKeyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return APIKeysClient.GetApiKeyResponseUnknownFailure(500)
    }
  }

  override suspend fun updateApiKey(request: ApiKeyUpdateDto, id: String): APIKeysClient.UpdateApiKeyResponse {
    try {
      val response = configuration.client.put("api-keys/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> APIKeysClient.UpdateApiKeyResponseSuccess(response.body<ApiKeyResponseDto>(), response.headers)
        else -> APIKeysClient.UpdateApiKeyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return APIKeysClient.UpdateApiKeyResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteApiKey(id: String): APIKeysClient.DeleteApiKeyResponse {
    try {
      val response = configuration.client.delete("api-keys/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> APIKeysClient.DeleteApiKeyResponseSuccess(response.headers)
        else -> APIKeysClient.DeleteApiKeyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return APIKeysClient.DeleteApiKeyResponseUnknownFailure(500)
    }
  }

  override suspend fun rotateApiKey(id: String): APIKeysClient.RotateApiKeyResponse {
    try {
      val response = configuration.client.post("api-keys/{id}/rotate".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        201 -> APIKeysClient.RotateApiKeyResponseSuccess(response.body<ApiKeyCreateResponseDto>(), response.headers)
        else -> APIKeysClient.RotateApiKeyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return APIKeysClient.RotateApiKeyResponseUnknownFailure(500)
    }
  }
}
