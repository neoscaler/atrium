package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetResponseDto
import app.atrium.`data`.immich.api.model.MetadataSearchDto
import app.atrium.`data`.immich.api.model.RandomSearchDto
import app.atrium.`data`.immich.api.model.SearchResponseDto
import app.atrium.`data`.immich.api.model.SearchStatisticsResponseDto
import app.atrium.`data`.immich.api.model.StatisticsSearchDto
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface SearchClient {
  /**
   * Search assets by metadata
   */
  public suspend fun searchAssets(
    request: MetadataSearchDto,
    key: String? = null,
    slug: String? = null,
  ): SearchAssetsResponse

  /**
   * Search random assets
   */
  public suspend fun searchRandom(request: RandomSearchDto): SearchRandomResponse

  /**
   * Search asset statistics
   */
  public suspend fun searchAssetStatistics(request: StatisticsSearchDto): SearchAssetStatisticsResponse

  @Serializable
  public sealed class SearchAssetsResponse : OperationResponse<SearchResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchAssetsResponseSuccess(
    override val body: SearchResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchAssetsResponse(),
      OperationResponseSuccess<SearchResponseDto>

  @Serializable
  public data class SearchAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchAssetsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SearchRandomResponse : OperationResponse<List<AssetResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchRandomResponseSuccess(
    override val body: List<AssetResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchRandomResponse(),
      OperationResponseSuccess<List<AssetResponseDto>>

  @Serializable
  public data class SearchRandomResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchRandomResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SearchAssetStatisticsResponse : OperationResponse<SearchStatisticsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchAssetStatisticsResponseSuccess(
    override val body: SearchStatisticsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchAssetStatisticsResponse(),
      OperationResponseSuccess<SearchStatisticsResponseDto>

  @Serializable
  public data class SearchAssetStatisticsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchAssetStatisticsResponse(),
      OperationResponseUnknownFailure
}

public fun SearchClient(configuration: ClientConfiguration = defaultClientConfiguration): SearchClient = DefaultSearchClient(configuration)

public class DefaultSearchClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : SearchClient {
  override suspend fun searchAssets(
    request: MetadataSearchDto,
    key: String?,
    slug: String?,
  ): SearchClient.SearchAssetsResponse {
    try {
      val response = configuration.client.post("search/metadata") {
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
        200 -> SearchClient.SearchAssetsResponseSuccess(response.body<SearchResponseDto>(), response.headers)
        else -> SearchClient.SearchAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SearchClient.SearchAssetsResponseUnknownFailure(500)
    }
  }

  override suspend fun searchRandom(request: RandomSearchDto): SearchClient.SearchRandomResponse {
    try {
      val response = configuration.client.post("search/random") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> SearchClient.SearchRandomResponseSuccess(response.body<List<AssetResponseDto>>(), response.headers)
        else -> SearchClient.SearchRandomResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SearchClient.SearchRandomResponseUnknownFailure(500)
    }
  }

  override suspend fun searchAssetStatistics(request: StatisticsSearchDto): SearchClient.SearchAssetStatisticsResponse {
    try {
      val response = configuration.client.post("search/statistics") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> SearchClient.SearchAssetStatisticsResponseSuccess(response.body<SearchStatisticsResponseDto>(), response.headers)
        else -> SearchClient.SearchAssetStatisticsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SearchClient.SearchAssetStatisticsResponseUnknownFailure(500)
    }
  }
}
