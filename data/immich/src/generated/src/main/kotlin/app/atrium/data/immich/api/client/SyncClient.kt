package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.SyncAckDeleteDto
import app.atrium.`data`.immich.api.model.SyncAckDto
import app.atrium.`data`.immich.api.model.SyncAckSetDto
import app.atrium.`data`.immich.api.model.SyncStreamDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface SyncClient {
  /**
   * Retrieve acknowledgements
   */
  public suspend fun getSyncAck(): GetSyncAckResponse

  /**
   * Acknowledge changes
   */
  public suspend fun sendSyncAck(request: SyncAckSetDto): SendSyncAckResponse

  /**
   * Delete acknowledgements
   */
  public suspend fun deleteSyncAck(request: SyncAckDeleteDto): DeleteSyncAckResponse

  /**
   * Stream sync changes
   */
  public suspend fun getSyncStream(request: SyncStreamDto): GetSyncStreamResponse

  @Serializable
  public sealed class GetSyncAckResponse : OperationResponse<List<SyncAckDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSyncAckResponseSuccess(
    override val body: List<SyncAckDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSyncAckResponse(),
      OperationResponseSuccess<List<SyncAckDto>>

  @Serializable
  public data class GetSyncAckResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSyncAckResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SendSyncAckResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SendSyncAckResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendSyncAckResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SendSyncAckResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendSyncAckResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteSyncAckResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteSyncAckResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteSyncAckResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteSyncAckResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteSyncAckResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetSyncStreamResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSyncStreamResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSyncStreamResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetSyncStreamResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSyncStreamResponse(),
      OperationResponseUnknownFailure
}

public fun SyncClient(configuration: ClientConfiguration = defaultClientConfiguration): SyncClient = DefaultSyncClient(configuration)

public class DefaultSyncClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : SyncClient {
  override suspend fun getSyncAck(): SyncClient.GetSyncAckResponse {
    try {
      val response = configuration.client.`get`("sync/ack") {
      }
      return when (response.status.value) {
        200 -> SyncClient.GetSyncAckResponseSuccess(response.body<List<SyncAckDto>>(), response.headers)
        else -> SyncClient.GetSyncAckResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SyncClient.GetSyncAckResponseUnknownFailure(500)
    }
  }

  override suspend fun sendSyncAck(request: SyncAckSetDto): SyncClient.SendSyncAckResponse {
    try {
      val response = configuration.client.post("sync/ack") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> SyncClient.SendSyncAckResponseSuccess(response.headers)
        else -> SyncClient.SendSyncAckResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SyncClient.SendSyncAckResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteSyncAck(request: SyncAckDeleteDto): SyncClient.DeleteSyncAckResponse {
    try {
      val response = configuration.client.delete("sync/ack") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> SyncClient.DeleteSyncAckResponseSuccess(response.headers)
        else -> SyncClient.DeleteSyncAckResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SyncClient.DeleteSyncAckResponseUnknownFailure(500)
    }
  }

  override suspend fun getSyncStream(request: SyncStreamDto): SyncClient.GetSyncStreamResponse {
    try {
      val response = configuration.client.post("sync/stream") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> SyncClient.GetSyncStreamResponseSuccess(response.headers)
        else -> SyncClient.GetSyncStreamResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SyncClient.GetSyncStreamResponseUnknownFailure(500)
    }
  }
}
