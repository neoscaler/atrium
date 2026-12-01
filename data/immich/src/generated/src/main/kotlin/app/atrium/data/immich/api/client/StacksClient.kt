package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.BulkIdsDto
import app.atrium.`data`.immich.api.model.StackCreateDto
import app.atrium.`data`.immich.api.model.StackResponseDto
import app.atrium.`data`.immich.api.model.StackUpdateDto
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

public interface StacksClient {
  /**
   * Retrieve stacks
   */
  public suspend fun searchStacks(primaryAssetId: String? = null): SearchStacksResponse

  /**
   * Create a stack
   */
  public suspend fun createStack(request: StackCreateDto): CreateStackResponse

  /**
   * Delete stacks
   */
  public suspend fun deleteStacks(request: BulkIdsDto): DeleteStacksResponse

  /**
   * Retrieve a stack
   */
  public suspend fun getStack(id: String): GetStackResponse

  /**
   * Update a stack
   */
  public suspend fun updateStack(request: StackUpdateDto, id: String): UpdateStackResponse

  /**
   * Delete a stack
   */
  public suspend fun deleteStack(id: String): DeleteStackResponse

  /**
   * Remove an asset from a stack
   */
  public suspend fun removeAssetFromStack(assetId: String, id: String): RemoveAssetFromStackResponse

  @Serializable
  public sealed class SearchStacksResponse : OperationResponse<List<StackResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchStacksResponseSuccess(
    override val body: List<StackResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchStacksResponse(),
      OperationResponseSuccess<List<StackResponseDto>>

  @Serializable
  public data class SearchStacksResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchStacksResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateStackResponse : OperationResponse<StackResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateStackResponseSuccess(
    override val body: StackResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateStackResponse(),
      OperationResponseSuccess<StackResponseDto>

  @Serializable
  public data class CreateStackResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateStackResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteStacksResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteStacksResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteStacksResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteStacksResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteStacksResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetStackResponse : OperationResponse<StackResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetStackResponseSuccess(
    override val body: StackResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStackResponse(),
      OperationResponseSuccess<StackResponseDto>

  @Serializable
  public data class GetStackResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStackResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateStackResponse : OperationResponse<StackResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateStackResponseSuccess(
    override val body: StackResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateStackResponse(),
      OperationResponseSuccess<StackResponseDto>

  @Serializable
  public data class UpdateStackResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateStackResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteStackResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteStackResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteStackResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteStackResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteStackResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RemoveAssetFromStackResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RemoveAssetFromStackResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveAssetFromStackResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class RemoveAssetFromStackResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveAssetFromStackResponse(),
      OperationResponseUnknownFailure
}

public fun StacksClient(configuration: ClientConfiguration = defaultClientConfiguration): StacksClient = DefaultStacksClient(configuration)

public class DefaultStacksClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : StacksClient {
  override suspend fun searchStacks(primaryAssetId: String?): StacksClient.SearchStacksResponse {
    try {
      val response = configuration.client.`get`("stacks") {
        url {
          if (primaryAssetId != null) {
            parameters.append("primaryAssetId", primaryAssetId)
          }
        }
      }
      return when (response.status.value) {
        200 -> StacksClient.SearchStacksResponseSuccess(response.body<List<StackResponseDto>>(), response.headers)
        else -> StacksClient.SearchStacksResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return StacksClient.SearchStacksResponseUnknownFailure(500)
    }
  }

  override suspend fun createStack(request: StackCreateDto): StacksClient.CreateStackResponse {
    try {
      val response = configuration.client.post("stacks") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> StacksClient.CreateStackResponseSuccess(response.body<StackResponseDto>(), response.headers)
        else -> StacksClient.CreateStackResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return StacksClient.CreateStackResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteStacks(request: BulkIdsDto): StacksClient.DeleteStacksResponse {
    try {
      val response = configuration.client.delete("stacks") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> StacksClient.DeleteStacksResponseSuccess(response.headers)
        else -> StacksClient.DeleteStacksResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return StacksClient.DeleteStacksResponseUnknownFailure(500)
    }
  }

  override suspend fun getStack(id: String): StacksClient.GetStackResponse {
    try {
      val response = configuration.client.`get`("stacks/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> StacksClient.GetStackResponseSuccess(response.body<StackResponseDto>(), response.headers)
        else -> StacksClient.GetStackResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return StacksClient.GetStackResponseUnknownFailure(500)
    }
  }

  override suspend fun updateStack(request: StackUpdateDto, id: String): StacksClient.UpdateStackResponse {
    try {
      val response = configuration.client.put("stacks/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> StacksClient.UpdateStackResponseSuccess(response.body<StackResponseDto>(), response.headers)
        else -> StacksClient.UpdateStackResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return StacksClient.UpdateStackResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteStack(id: String): StacksClient.DeleteStackResponse {
    try {
      val response = configuration.client.delete("stacks/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> StacksClient.DeleteStackResponseSuccess(response.headers)
        else -> StacksClient.DeleteStackResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return StacksClient.DeleteStackResponseUnknownFailure(500)
    }
  }

  override suspend fun removeAssetFromStack(assetId: String, id: String): StacksClient.RemoveAssetFromStackResponse {
    try {
      val response = configuration.client.delete("stacks/{id}/assets/{assetId}".replace("/{assetId}", "/${assetId.encodeURLPathPart()}").replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> StacksClient.RemoveAssetFromStackResponseSuccess(response.headers)
        else -> StacksClient.RemoveAssetFromStackResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return StacksClient.RemoveAssetFromStackResponseUnknownFailure(500)
    }
  }
}
