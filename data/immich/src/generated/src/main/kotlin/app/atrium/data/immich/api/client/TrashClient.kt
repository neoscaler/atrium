package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.BulkIdsDto
import app.atrium.`data`.immich.api.model.TrashResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface TrashClient {
  /**
   * Empty trash
   */
  public suspend fun emptyTrash(): EmptyTrashResponse

  /**
   * Restore trash
   */
  public suspend fun restoreTrash(): RestoreTrashResponse

  /**
   * Restore assets
   */
  public suspend fun restoreAssets(request: BulkIdsDto): RestoreAssetsResponse

  @Serializable
  public sealed class EmptyTrashResponse : OperationResponse<TrashResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class EmptyTrashResponseSuccess(
    override val body: TrashResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : EmptyTrashResponse(),
      OperationResponseSuccess<TrashResponseDto>

  @Serializable
  public data class EmptyTrashResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : EmptyTrashResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RestoreTrashResponse : OperationResponse<TrashResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RestoreTrashResponseSuccess(
    override val body: TrashResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RestoreTrashResponse(),
      OperationResponseSuccess<TrashResponseDto>

  @Serializable
  public data class RestoreTrashResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RestoreTrashResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RestoreAssetsResponse : OperationResponse<TrashResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RestoreAssetsResponseSuccess(
    override val body: TrashResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RestoreAssetsResponse(),
      OperationResponseSuccess<TrashResponseDto>

  @Serializable
  public data class RestoreAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RestoreAssetsResponse(),
      OperationResponseUnknownFailure
}

public fun TrashClient(configuration: ClientConfiguration = defaultClientConfiguration): TrashClient = DefaultTrashClient(configuration)

public class DefaultTrashClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : TrashClient {
  override suspend fun emptyTrash(): TrashClient.EmptyTrashResponse {
    try {
      val response = configuration.client.post("trash/empty") {
      }
      return when (response.status.value) {
        200 -> TrashClient.EmptyTrashResponseSuccess(response.body<TrashResponseDto>(), response.headers)
        else -> TrashClient.EmptyTrashResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TrashClient.EmptyTrashResponseUnknownFailure(500)
    }
  }

  override suspend fun restoreTrash(): TrashClient.RestoreTrashResponse {
    try {
      val response = configuration.client.post("trash/restore") {
      }
      return when (response.status.value) {
        200 -> TrashClient.RestoreTrashResponseSuccess(response.body<TrashResponseDto>(), response.headers)
        else -> TrashClient.RestoreTrashResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TrashClient.RestoreTrashResponseUnknownFailure(500)
    }
  }

  override suspend fun restoreAssets(request: BulkIdsDto): TrashClient.RestoreAssetsResponse {
    try {
      val response = configuration.client.post("trash/restore/assets") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> TrashClient.RestoreAssetsResponseSuccess(response.body<TrashResponseDto>(), response.headers)
        else -> TrashClient.RestoreAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TrashClient.RestoreAssetsResponseUnknownFailure(500)
    }
  }
}
