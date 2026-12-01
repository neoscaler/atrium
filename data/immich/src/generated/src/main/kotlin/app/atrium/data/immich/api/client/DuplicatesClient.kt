package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.BulkIdResponseDto
import app.atrium.`data`.immich.api.model.BulkIdsDto
import app.atrium.`data`.immich.api.model.DuplicateResolveDto
import app.atrium.`data`.immich.api.model.DuplicateResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.post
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

public interface DuplicatesClient {
  /**
   * Retrieve duplicates
   */
  public suspend fun getAssetDuplicates(): GetAssetDuplicatesResponse

  /**
   * Delete duplicates
   */
  public suspend fun deleteDuplicates(request: BulkIdsDto): DeleteDuplicatesResponse

  /**
   * Resolve duplicate groups
   */
  public suspend fun resolveDuplicates(request: DuplicateResolveDto): ResolveDuplicatesResponse

  /**
   * Dismiss a duplicate group
   */
  public suspend fun deleteDuplicate(id: String): DeleteDuplicateResponse

  @Serializable
  public sealed class GetAssetDuplicatesResponse : OperationResponse<List<DuplicateResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAssetDuplicatesResponseSuccess(
    override val body: List<DuplicateResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetDuplicatesResponse(),
      OperationResponseSuccess<List<DuplicateResponseDto>>

  @Serializable
  public data class GetAssetDuplicatesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetDuplicatesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteDuplicatesResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteDuplicatesResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteDuplicatesResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteDuplicatesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteDuplicatesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ResolveDuplicatesResponse : OperationResponse<List<BulkIdResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ResolveDuplicatesResponseSuccess(
    override val body: List<BulkIdResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ResolveDuplicatesResponse(),
      OperationResponseSuccess<List<BulkIdResponseDto>>

  @Serializable
  public data class ResolveDuplicatesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ResolveDuplicatesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteDuplicateResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteDuplicateResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteDuplicateResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteDuplicateResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteDuplicateResponse(),
      OperationResponseUnknownFailure
}

public fun DuplicatesClient(configuration: ClientConfiguration = defaultClientConfiguration): DuplicatesClient = DefaultDuplicatesClient(configuration)

public class DefaultDuplicatesClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : DuplicatesClient {
  override suspend fun getAssetDuplicates(): DuplicatesClient.GetAssetDuplicatesResponse {
    try {
      val response = configuration.client.`get`("duplicates") {
      }
      return when (response.status.value) {
        200 -> DuplicatesClient.GetAssetDuplicatesResponseSuccess(response.body<List<DuplicateResponseDto>>(), response.headers)
        else -> DuplicatesClient.GetAssetDuplicatesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DuplicatesClient.GetAssetDuplicatesResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteDuplicates(request: BulkIdsDto): DuplicatesClient.DeleteDuplicatesResponse {
    try {
      val response = configuration.client.delete("duplicates") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> DuplicatesClient.DeleteDuplicatesResponseSuccess(response.headers)
        else -> DuplicatesClient.DeleteDuplicatesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DuplicatesClient.DeleteDuplicatesResponseUnknownFailure(500)
    }
  }

  override suspend fun resolveDuplicates(request: DuplicateResolveDto): DuplicatesClient.ResolveDuplicatesResponse {
    try {
      val response = configuration.client.post("duplicates/resolve") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> DuplicatesClient.ResolveDuplicatesResponseSuccess(response.body<List<BulkIdResponseDto>>(), response.headers)
        else -> DuplicatesClient.ResolveDuplicatesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DuplicatesClient.ResolveDuplicatesResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteDuplicate(id: String): DuplicatesClient.DeleteDuplicateResponse {
    try {
      val response = configuration.client.delete("duplicates/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> DuplicatesClient.DeleteDuplicateResponseSuccess(response.headers)
        else -> DuplicatesClient.DeleteDuplicateResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DuplicatesClient.DeleteDuplicateResponseUnknownFailure(500)
    }
  }
}
