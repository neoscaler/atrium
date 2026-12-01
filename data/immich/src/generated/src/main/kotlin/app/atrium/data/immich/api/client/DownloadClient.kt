package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.DownloadArchiveDto
import app.atrium.`data`.immich.api.model.DownloadInfoDto
import app.atrium.`data`.immich.api.model.DownloadResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.ByteArray
import kotlin.Int
import kotlin.String
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface DownloadClient {
  /**
   * Download asset archive
   */
  public suspend fun downloadArchive(
    request: DownloadArchiveDto,
    key: String? = null,
    slug: String? = null,
  ): DownloadArchiveResponse

  /**
   * Retrieve download information
   */
  public suspend fun getDownloadInfo(
    request: DownloadInfoDto,
    key: String? = null,
    slug: String? = null,
  ): GetDownloadInfoResponse

  @Serializable
  public sealed class DownloadArchiveResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DownloadArchiveResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadArchiveResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class DownloadArchiveResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadArchiveResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetDownloadInfoResponse : OperationResponse<DownloadResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetDownloadInfoResponseSuccess(
    override val body: DownloadResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetDownloadInfoResponse(),
      OperationResponseSuccess<DownloadResponseDto>

  @Serializable
  public data class GetDownloadInfoResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetDownloadInfoResponse(),
      OperationResponseUnknownFailure
}

public fun DownloadClient(configuration: ClientConfiguration = defaultClientConfiguration): DownloadClient = DefaultDownloadClient(configuration)

public class DefaultDownloadClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : DownloadClient {
  override suspend fun downloadArchive(
    request: DownloadArchiveDto,
    key: String?,
    slug: String?,
  ): DownloadClient.DownloadArchiveResponse {
    try {
      val response = configuration.client.post("download/archive") {
        accept(ContentType.parse("application/octet-stream"))
        url {
          if (key != null) {
            parameters.append("key", key)
          }
          if (slug != null) {
            parameters.append("slug", slug)
          }
        }
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> DownloadClient.DownloadArchiveResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> DownloadClient.DownloadArchiveResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DownloadClient.DownloadArchiveResponseUnknownFailure(500)
    }
  }

  override suspend fun getDownloadInfo(
    request: DownloadInfoDto,
    key: String?,
    slug: String?,
  ): DownloadClient.GetDownloadInfoResponse {
    try {
      val response = configuration.client.post("download/info") {
        url {
          if (key != null) {
            parameters.append("key", key)
          }
          if (slug != null) {
            parameters.append("slug", slug)
          }
        }
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> DownloadClient.GetDownloadInfoResponseSuccess(response.body<DownloadResponseDto>(), response.headers)
        else -> DownloadClient.GetDownloadInfoResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DownloadClient.GetDownloadInfoResponseUnknownFailure(500)
    }
  }
}
