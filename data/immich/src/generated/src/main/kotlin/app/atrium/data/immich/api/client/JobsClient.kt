package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.JobCreateDto
import app.atrium.`data`.immich.api.model.QueueCommandDto
import app.atrium.`data`.immich.api.model.QueueName
import app.atrium.`data`.immich.api.model.QueueResponseLegacyDto
import app.atrium.`data`.immich.api.model.QueuesResponseLegacyDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Int
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface JobsClient {
  /**
   * Retrieve queue counts and status
   */
  public suspend fun getQueuesLegacy(): GetQueuesLegacyResponse

  /**
   * Create a manual job
   */
  public suspend fun createJob(request: JobCreateDto): CreateJobResponse

  /**
   * Run jobs
   */
  public suspend fun runQueueCommandLegacy(request: QueueCommandDto, name: QueueName): RunQueueCommandLegacyResponse

  @Serializable
  public sealed class GetQueuesLegacyResponse : OperationResponse<QueuesResponseLegacyDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetQueuesLegacyResponseSuccess(
    override val body: QueuesResponseLegacyDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetQueuesLegacyResponse(),
      OperationResponseSuccess<QueuesResponseLegacyDto>

  @Serializable
  public data class GetQueuesLegacyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetQueuesLegacyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateJobResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateJobResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateJobResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateJobResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateJobResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RunQueueCommandLegacyResponse : OperationResponse<QueueResponseLegacyDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RunQueueCommandLegacyResponseSuccess(
    override val body: QueueResponseLegacyDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RunQueueCommandLegacyResponse(),
      OperationResponseSuccess<QueueResponseLegacyDto>

  @Serializable
  public data class RunQueueCommandLegacyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RunQueueCommandLegacyResponse(),
      OperationResponseUnknownFailure
}

public fun JobsClient(configuration: ClientConfiguration = defaultClientConfiguration): JobsClient = DefaultJobsClient(configuration)

public class DefaultJobsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : JobsClient {
  override suspend fun getQueuesLegacy(): JobsClient.GetQueuesLegacyResponse {
    try {
      val response = configuration.client.`get`("jobs") {
      }
      return when (response.status.value) {
        200 -> JobsClient.GetQueuesLegacyResponseSuccess(response.body<QueuesResponseLegacyDto>(), response.headers)
        else -> JobsClient.GetQueuesLegacyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return JobsClient.GetQueuesLegacyResponseUnknownFailure(500)
    }
  }

  override suspend fun createJob(request: JobCreateDto): JobsClient.CreateJobResponse {
    try {
      val response = configuration.client.post("jobs") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> JobsClient.CreateJobResponseSuccess(response.headers)
        else -> JobsClient.CreateJobResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return JobsClient.CreateJobResponseUnknownFailure(500)
    }
  }

  override suspend fun runQueueCommandLegacy(request: QueueCommandDto, name: QueueName): JobsClient.RunQueueCommandLegacyResponse {
    try {
      val response = configuration.client.put("jobs/{name}".replace("/{name}", "/${name.serialName().encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> JobsClient.RunQueueCommandLegacyResponseSuccess(response.body<QueueResponseLegacyDto>(), response.headers)
        else -> JobsClient.RunQueueCommandLegacyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return JobsClient.RunQueueCommandLegacyResponseUnknownFailure(500)
    }
  }
}
