package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.MetadataSearchDto
import app.atrium.`data`.immich.api.model.SearchResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.String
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
}
