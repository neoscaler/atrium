package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetFileResponseDto
import app.atrium.`data`.immich.api.model.AssetFileType
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.delete
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.encodeURLPathPart
import kotlin.Boolean
import kotlin.ByteArray
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface AssetFilesClient {
  /**
   * Search asset files
   */
  public suspend fun searchAssetFiles(
    assetId: String,
    isEdited: Boolean? = null,
    isProgressive: Boolean? = null,
    isTransparent: Boolean? = null,
    type: AssetFileType? = null,
  ): SearchAssetFilesResponse

  /**
   * Retrieve an asset file
   */
  public suspend fun getAssetFile(id: String): GetAssetFileResponse

  /**
   * Delete an asset file
   */
  public suspend fun deleteAssetFile(id: String): DeleteAssetFileResponse

  /**
   * Download an asset file
   */
  public suspend fun downloadAssetFile(id: String): DownloadAssetFileResponse

  @Serializable
  public sealed class SearchAssetFilesResponse : OperationResponse<List<AssetFileResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchAssetFilesResponseSuccess(
    override val body: List<AssetFileResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchAssetFilesResponse(),
      OperationResponseSuccess<List<AssetFileResponseDto>>

  @Serializable
  public data class SearchAssetFilesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchAssetFilesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAssetFileResponse : OperationResponse<AssetFileResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAssetFileResponseSuccess(
    override val body: AssetFileResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetFileResponse(),
      OperationResponseSuccess<AssetFileResponseDto>

  @Serializable
  public data class GetAssetFileResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetFileResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteAssetFileResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteAssetFileResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAssetFileResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteAssetFileResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAssetFileResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DownloadAssetFileResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DownloadAssetFileResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadAssetFileResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class DownloadAssetFileResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadAssetFileResponse(),
      OperationResponseUnknownFailure
}

public fun AssetFilesClient(configuration: ClientConfiguration = defaultClientConfiguration): AssetFilesClient = DefaultAssetFilesClient(configuration)

public class DefaultAssetFilesClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AssetFilesClient {
  override suspend fun searchAssetFiles(
    assetId: String,
    isEdited: Boolean?,
    isProgressive: Boolean?,
    isTransparent: Boolean?,
    type: AssetFileType?,
  ): AssetFilesClient.SearchAssetFilesResponse {
    try {
      val response = configuration.client.`get`("asset-files") {
        url {
          parameters.append("assetId", assetId)
          if (isEdited != null) {
            parameters.append("isEdited", isEdited.toString())
          }
          if (isProgressive != null) {
            parameters.append("isProgressive", isProgressive.toString())
          }
          if (isTransparent != null) {
            parameters.append("isTransparent", isTransparent.toString())
          }
          if (type != null) {
            parameters.append("type", type.serialName())
          }
        }
      }
      return when (response.status.value) {
        200 -> AssetFilesClient.SearchAssetFilesResponseSuccess(response.body<List<AssetFileResponseDto>>(), response.headers)
        else -> AssetFilesClient.SearchAssetFilesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetFilesClient.SearchAssetFilesResponseUnknownFailure(500)
    }
  }

  override suspend fun getAssetFile(id: String): AssetFilesClient.GetAssetFileResponse {
    try {
      val response = configuration.client.`get`("asset-files/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> AssetFilesClient.GetAssetFileResponseSuccess(response.body<AssetFileResponseDto>(), response.headers)
        else -> AssetFilesClient.GetAssetFileResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetFilesClient.GetAssetFileResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteAssetFile(id: String): AssetFilesClient.DeleteAssetFileResponse {
    try {
      val response = configuration.client.delete("asset-files/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> AssetFilesClient.DeleteAssetFileResponseSuccess(response.headers)
        else -> AssetFilesClient.DeleteAssetFileResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetFilesClient.DeleteAssetFileResponseUnknownFailure(500)
    }
  }

  override suspend fun downloadAssetFile(id: String): AssetFilesClient.DownloadAssetFileResponse {
    try {
      val response = configuration.client.`get`("asset-files/{id}/download".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
      }
      return when (response.status.value) {
        200 -> AssetFilesClient.DownloadAssetFileResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> AssetFilesClient.DownloadAssetFileResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetFilesClient.DownloadAssetFileResponseUnknownFailure(500)
    }
  }
}
