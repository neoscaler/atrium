package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.MemoryCreateDto
import app.atrium.`data`.immich.api.model.MemoryResponseDto
import app.atrium.`data`.immich.api.model.MemorySearchOrder
import app.atrium.`data`.immich.api.model.MemoryType
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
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
}
