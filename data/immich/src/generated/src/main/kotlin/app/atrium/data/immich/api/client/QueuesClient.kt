package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.QueueDeleteDto
import app.atrium.`data`.immich.api.model.QueueJobResponseDto
import app.atrium.`data`.immich.api.model.QueueJobStatus
import app.atrium.`data`.immich.api.model.QueueName
import app.atrium.`data`.immich.api.model.QueueResponseDto
import app.atrium.`data`.immich.api.model.QueueUpdateDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Int
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface QueuesClient {
  /**
   * List all queues
   */
  public suspend fun getQueues(): GetQueuesResponse

  /**
   * Retrieve a queue
   */
  public suspend fun getQueue(name: QueueName): GetQueueResponse

  /**
   * Update a queue
   */
  public suspend fun updateQueue(request: QueueUpdateDto, name: QueueName): UpdateQueueResponse

  /**
   * Retrieve queue jobs
   */
  public suspend fun getQueueJobs(name: QueueName, status: List<QueueJobStatus>? = null): GetQueueJobsResponse

  /**
   * Empty a queue
   */
  public suspend fun emptyQueue(request: QueueDeleteDto, name: QueueName): EmptyQueueResponse

  @Serializable
  public sealed class GetQueuesResponse : OperationResponse<List<QueueResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetQueuesResponseSuccess(
    override val body: List<QueueResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetQueuesResponse(),
      OperationResponseSuccess<List<QueueResponseDto>>

  @Serializable
  public data class GetQueuesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetQueuesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetQueueResponse : OperationResponse<QueueResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetQueueResponseSuccess(
    override val body: QueueResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetQueueResponse(),
      OperationResponseSuccess<QueueResponseDto>

  @Serializable
  public data class GetQueueResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetQueueResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateQueueResponse : OperationResponse<QueueResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateQueueResponseSuccess(
    override val body: QueueResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateQueueResponse(),
      OperationResponseSuccess<QueueResponseDto>

  @Serializable
  public data class UpdateQueueResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateQueueResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetQueueJobsResponse : OperationResponse<List<QueueJobResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetQueueJobsResponseSuccess(
    override val body: List<QueueJobResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetQueueJobsResponse(),
      OperationResponseSuccess<List<QueueJobResponseDto>>

  @Serializable
  public data class GetQueueJobsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetQueueJobsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class EmptyQueueResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class EmptyQueueResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : EmptyQueueResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class EmptyQueueResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : EmptyQueueResponse(),
      OperationResponseUnknownFailure
}

public fun QueuesClient(configuration: ClientConfiguration = defaultClientConfiguration): QueuesClient = DefaultQueuesClient(configuration)

public class DefaultQueuesClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : QueuesClient {
  override suspend fun getQueues(): QueuesClient.GetQueuesResponse {
    try {
      val response = configuration.client.`get`("queues") {
      }
      return when (response.status.value) {
        200 -> QueuesClient.GetQueuesResponseSuccess(response.body<List<QueueResponseDto>>(), response.headers)
        else -> QueuesClient.GetQueuesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return QueuesClient.GetQueuesResponseUnknownFailure(500)
    }
  }

  override suspend fun getQueue(name: QueueName): QueuesClient.GetQueueResponse {
    try {
      val response = configuration.client.`get`("queues/{name}".replace("/{name}", "/${name.serialName().encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> QueuesClient.GetQueueResponseSuccess(response.body<QueueResponseDto>(), response.headers)
        else -> QueuesClient.GetQueueResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return QueuesClient.GetQueueResponseUnknownFailure(500)
    }
  }

  override suspend fun updateQueue(request: QueueUpdateDto, name: QueueName): QueuesClient.UpdateQueueResponse {
    try {
      val response = configuration.client.put("queues/{name}".replace("/{name}", "/${name.serialName().encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> QueuesClient.UpdateQueueResponseSuccess(response.body<QueueResponseDto>(), response.headers)
        else -> QueuesClient.UpdateQueueResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return QueuesClient.UpdateQueueResponseUnknownFailure(500)
    }
  }

  override suspend fun getQueueJobs(name: QueueName, status: List<QueueJobStatus>?): QueuesClient.GetQueueJobsResponse {
    try {
      val response = configuration.client.`get`("queues/{name}/jobs".replace("/{name}", "/${name.serialName().encodeURLPathPart()}")) {
        url {
          if (status != null) {
            parameters.appendAll("status", status.map { it.serialName() })
          }
        }
      }
      return when (response.status.value) {
        200 -> QueuesClient.GetQueueJobsResponseSuccess(response.body<List<QueueJobResponseDto>>(), response.headers)
        else -> QueuesClient.GetQueueJobsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return QueuesClient.GetQueueJobsResponseUnknownFailure(500)
    }
  }

  override suspend fun emptyQueue(request: QueueDeleteDto, name: QueueName): QueuesClient.EmptyQueueResponse {
    try {
      val response = configuration.client.delete("queues/{name}/jobs".replace("/{name}", "/${name.serialName().encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> QueuesClient.EmptyQueueResponseSuccess(response.headers)
        else -> QueuesClient.EmptyQueueResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return QueuesClient.EmptyQueueResponseUnknownFailure(500)
    }
  }
}
