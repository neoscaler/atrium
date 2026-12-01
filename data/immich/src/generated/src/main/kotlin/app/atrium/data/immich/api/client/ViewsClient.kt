package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface ViewsClient {
  /**
   * Retrieve assets by original path
   */
  public suspend fun getAssetsByOriginalPath(path: String): GetAssetsByOriginalPathResponse

  /**
   * Retrieve unique paths
   */
  public suspend fun getUniqueOriginalPaths(): GetUniqueOriginalPathsResponse

  @Serializable
  public sealed class GetAssetsByOriginalPathResponse : OperationResponse<List<AssetResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAssetsByOriginalPathResponseSuccess(
    override val body: List<AssetResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetsByOriginalPathResponse(),
      OperationResponseSuccess<List<AssetResponseDto>>

  @Serializable
  public data class GetAssetsByOriginalPathResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetsByOriginalPathResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUniqueOriginalPathsResponse : OperationResponse<List<String>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUniqueOriginalPathsResponseSuccess(
    override val body: List<String>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUniqueOriginalPathsResponse(),
      OperationResponseSuccess<List<String>>

  @Serializable
  public data class GetUniqueOriginalPathsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUniqueOriginalPathsResponse(),
      OperationResponseUnknownFailure
}

public fun ViewsClient(configuration: ClientConfiguration = defaultClientConfiguration): ViewsClient = DefaultViewsClient(configuration)

public class DefaultViewsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ViewsClient {
  override suspend fun getAssetsByOriginalPath(path: String): ViewsClient.GetAssetsByOriginalPathResponse {
    try {
      val response = configuration.client.`get`("view/folder") {
        url {
          parameters.append("path", path)
        }
      }
      return when (response.status.value) {
        200 -> ViewsClient.GetAssetsByOriginalPathResponseSuccess(response.body<List<AssetResponseDto>>(), response.headers)
        else -> ViewsClient.GetAssetsByOriginalPathResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ViewsClient.GetAssetsByOriginalPathResponseUnknownFailure(500)
    }
  }

  override suspend fun getUniqueOriginalPaths(): ViewsClient.GetUniqueOriginalPathsResponse {
    try {
      val response = configuration.client.`get`("view/folder/unique-paths") {
      }
      return when (response.status.value) {
        200 -> ViewsClient.GetUniqueOriginalPathsResponseSuccess(response.body<List<String>>(), response.headers)
        else -> ViewsClient.GetUniqueOriginalPathsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ViewsClient.GetUniqueOriginalPathsResponseUnknownFailure(500)
    }
  }
}
