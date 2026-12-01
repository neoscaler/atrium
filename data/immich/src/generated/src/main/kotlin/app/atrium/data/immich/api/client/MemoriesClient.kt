package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.BulkIdResponseDto
import app.atrium.`data`.immich.api.model.BulkIdsDto
import app.atrium.`data`.immich.api.model.MemoryCreateDto
import app.atrium.`data`.immich.api.model.MemoryResponseDto
import app.atrium.`data`.immich.api.model.MemorySearchOrder
import app.atrium.`data`.immich.api.model.MemoryStatisticsResponseDto
import app.atrium.`data`.immich.api.model.MemoryType
import app.atrium.`data`.immich.api.model.MemoryUpdateDto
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
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface MemoriesClient {
  /**
   * Retrieve memories
   */
  public suspend fun searchMemories(
    `for`: String? = null,
    id: String? = null,
    isSaved: Boolean? = null,
    isTrashed: Boolean? = null,
    isUpcoming: Boolean? = null,
    order: MemorySearchOrder? = null,
    page: Long? = null,
    size: Long? = null,
    type: MemoryType? = null,
  ): SearchMemoriesResponse

  /**
   * Create a memory
   */
  public suspend fun createMemory(request: MemoryCreateDto): CreateMemoryResponse

  /**
   * Retrieve memories statistics
   */
  public suspend fun memoriesStatistics(
    `for`: String? = null,
    id: String? = null,
    isSaved: Boolean? = null,
    isTrashed: Boolean? = null,
    isUpcoming: Boolean? = null,
    order: MemorySearchOrder? = null,
    page: Long? = null,
    size: Long? = null,
    type: MemoryType? = null,
  ): MemoriesStatisticsResponse

  /**
   * Retrieve a memory
   */
  public suspend fun getMemory(id: String): GetMemoryResponse

  /**
   * Update a memory
   */
  public suspend fun updateMemory(request: MemoryUpdateDto, id: String): UpdateMemoryResponse

  /**
   * Delete a memory
   */
  public suspend fun deleteMemory(id: String): DeleteMemoryResponse

  /**
   * Add assets to a memory
   */
  public suspend fun addMemoryAssets(request: BulkIdsDto, id: String): AddMemoryAssetsResponse

  /**
   * Remove assets from a memory
   */
  public suspend fun removeMemoryAssets(request: BulkIdsDto, id: String): RemoveMemoryAssetsResponse

  @Serializable
  public sealed class SearchMemoriesResponse : OperationResponse<List<MemoryResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchMemoriesResponseSuccess(
    override val body: List<MemoryResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchMemoriesResponse(),
      OperationResponseSuccess<List<MemoryResponseDto>>

  @Serializable
  public data class SearchMemoriesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchMemoriesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateMemoryResponse : OperationResponse<MemoryResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateMemoryResponseSuccess(
    override val body: MemoryResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMemoryResponse(),
      OperationResponseSuccess<MemoryResponseDto>

  @Serializable
  public data class CreateMemoryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMemoryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class MemoriesStatisticsResponse : OperationResponse<MemoryStatisticsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class MemoriesStatisticsResponseSuccess(
    override val body: MemoryStatisticsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MemoriesStatisticsResponse(),
      OperationResponseSuccess<MemoryStatisticsResponseDto>

  @Serializable
  public data class MemoriesStatisticsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MemoriesStatisticsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMemoryResponse : OperationResponse<MemoryResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMemoryResponseSuccess(
    override val body: MemoryResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMemoryResponse(),
      OperationResponseSuccess<MemoryResponseDto>

  @Serializable
  public data class GetMemoryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMemoryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateMemoryResponse : OperationResponse<MemoryResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateMemoryResponseSuccess(
    override val body: MemoryResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateMemoryResponse(),
      OperationResponseSuccess<MemoryResponseDto>

  @Serializable
  public data class UpdateMemoryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateMemoryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteMemoryResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteMemoryResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteMemoryResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteMemoryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteMemoryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class AddMemoryAssetsResponse : OperationResponse<List<BulkIdResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AddMemoryAssetsResponseSuccess(
    override val body: List<BulkIdResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AddMemoryAssetsResponse(),
      OperationResponseSuccess<List<BulkIdResponseDto>>

  @Serializable
  public data class AddMemoryAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AddMemoryAssetsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RemoveMemoryAssetsResponse : OperationResponse<List<BulkIdResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RemoveMemoryAssetsResponseSuccess(
    override val body: List<BulkIdResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveMemoryAssetsResponse(),
      OperationResponseSuccess<List<BulkIdResponseDto>>

  @Serializable
  public data class RemoveMemoryAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveMemoryAssetsResponse(),
      OperationResponseUnknownFailure
}

public fun MemoriesClient(configuration: ClientConfiguration = defaultClientConfiguration): MemoriesClient = DefaultMemoriesClient(configuration)

public class DefaultMemoriesClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : MemoriesClient {
  override suspend fun searchMemories(
    `for`: String?,
    id: String?,
    isSaved: Boolean?,
    isTrashed: Boolean?,
    isUpcoming: Boolean?,
    order: MemorySearchOrder?,
    page: Long?,
    size: Long?,
    type: MemoryType?,
  ): MemoriesClient.SearchMemoriesResponse {
    try {
      val response = configuration.client.`get`("memories") {
        url {
          if (`for` != null) {
            parameters.append("for", `for`)
          }
          if (id != null) {
            parameters.append("id", id)
          }
          if (isSaved != null) {
            parameters.append("isSaved", isSaved.toString())
          }
          if (isTrashed != null) {
            parameters.append("isTrashed", isTrashed.toString())
          }
          if (isUpcoming != null) {
            parameters.append("isUpcoming", isUpcoming.toString())
          }
          if (order != null) {
            parameters.append("order", order.serialName())
          }
          if (page != null) {
            parameters.append("page", page.toString())
          }
          if (size != null) {
            parameters.append("size", size.toString())
          }
          if (type != null) {
            parameters.append("type", type.serialName())
          }
        }
      }
      return when (response.status.value) {
        200 -> MemoriesClient.SearchMemoriesResponseSuccess(response.body<List<MemoryResponseDto>>(), response.headers)
        else -> MemoriesClient.SearchMemoriesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MemoriesClient.SearchMemoriesResponseUnknownFailure(500)
    }
  }

  override suspend fun createMemory(request: MemoryCreateDto): MemoriesClient.CreateMemoryResponse {
    try {
      val response = configuration.client.post("memories") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> MemoriesClient.CreateMemoryResponseSuccess(response.body<MemoryResponseDto>(), response.headers)
        else -> MemoriesClient.CreateMemoryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MemoriesClient.CreateMemoryResponseUnknownFailure(500)
    }
  }

  override suspend fun memoriesStatistics(
    `for`: String?,
    id: String?,
    isSaved: Boolean?,
    isTrashed: Boolean?,
    isUpcoming: Boolean?,
    order: MemorySearchOrder?,
    page: Long?,
    size: Long?,
    type: MemoryType?,
  ): MemoriesClient.MemoriesStatisticsResponse {
    try {
      val response = configuration.client.`get`("memories/statistics") {
        url {
          if (`for` != null) {
            parameters.append("for", `for`)
          }
          if (id != null) {
            parameters.append("id", id)
          }
          if (isSaved != null) {
            parameters.append("isSaved", isSaved.toString())
          }
          if (isTrashed != null) {
            parameters.append("isTrashed", isTrashed.toString())
          }
          if (isUpcoming != null) {
            parameters.append("isUpcoming", isUpcoming.toString())
          }
          if (order != null) {
            parameters.append("order", order.serialName())
          }
          if (page != null) {
            parameters.append("page", page.toString())
          }
          if (size != null) {
            parameters.append("size", size.toString())
          }
          if (type != null) {
            parameters.append("type", type.serialName())
          }
        }
      }
      return when (response.status.value) {
        200 -> MemoriesClient.MemoriesStatisticsResponseSuccess(response.body<MemoryStatisticsResponseDto>(), response.headers)
        else -> MemoriesClient.MemoriesStatisticsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MemoriesClient.MemoriesStatisticsResponseUnknownFailure(500)
    }
  }

  override suspend fun getMemory(id: String): MemoriesClient.GetMemoryResponse {
    try {
      val response = configuration.client.`get`("memories/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> MemoriesClient.GetMemoryResponseSuccess(response.body<MemoryResponseDto>(), response.headers)
        else -> MemoriesClient.GetMemoryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MemoriesClient.GetMemoryResponseUnknownFailure(500)
    }
  }

  override suspend fun updateMemory(request: MemoryUpdateDto, id: String): MemoriesClient.UpdateMemoryResponse {
    try {
      val response = configuration.client.put("memories/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> MemoriesClient.UpdateMemoryResponseSuccess(response.body<MemoryResponseDto>(), response.headers)
        else -> MemoriesClient.UpdateMemoryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MemoriesClient.UpdateMemoryResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteMemory(id: String): MemoriesClient.DeleteMemoryResponse {
    try {
      val response = configuration.client.delete("memories/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> MemoriesClient.DeleteMemoryResponseSuccess(response.headers)
        else -> MemoriesClient.DeleteMemoryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MemoriesClient.DeleteMemoryResponseUnknownFailure(500)
    }
  }

  override suspend fun addMemoryAssets(request: BulkIdsDto, id: String): MemoriesClient.AddMemoryAssetsResponse {
    try {
      val response = configuration.client.put("memories/{id}/assets".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> MemoriesClient.AddMemoryAssetsResponseSuccess(response.body<List<BulkIdResponseDto>>(), response.headers)
        else -> MemoriesClient.AddMemoryAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MemoriesClient.AddMemoryAssetsResponseUnknownFailure(500)
    }
  }

  override suspend fun removeMemoryAssets(request: BulkIdsDto, id: String): MemoriesClient.RemoveMemoryAssetsResponse {
    try {
      val response = configuration.client.delete("memories/{id}/assets".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> MemoriesClient.RemoveMemoryAssetsResponseSuccess(response.body<List<BulkIdResponseDto>>(), response.headers)
        else -> MemoriesClient.RemoveMemoryAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MemoriesClient.RemoveMemoryAssetsResponseUnknownFailure(500)
    }
  }
}
