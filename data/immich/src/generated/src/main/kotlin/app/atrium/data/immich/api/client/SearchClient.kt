package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetResponseDto
import app.atrium.`data`.immich.api.model.AssetTypeEnum
import app.atrium.`data`.immich.api.model.AssetVisibility
import app.atrium.`data`.immich.api.model.MetadataSearchDto
import app.atrium.`data`.immich.api.model.PersonResponseDto
import app.atrium.`data`.immich.api.model.PlacesResponseDto
import app.atrium.`data`.immich.api.model.RandomSearchDto
import app.atrium.`data`.immich.api.model.SearchExploreResponseDto
import app.atrium.`data`.immich.api.model.SearchResponseDto
import app.atrium.`data`.immich.api.model.SearchStatisticsResponseDto
import app.atrium.`data`.immich.api.model.SearchSuggestionType
import app.atrium.`data`.immich.api.model.SmartSearchDto
import app.atrium.`data`.immich.api.model.StatisticsSearchDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface SearchClient {
  /**
   * Retrieve assets by city
   */
  public suspend fun getAssetsByCity(): GetAssetsByCityResponse

  /**
   * Retrieve explore data
   */
  public suspend fun getExploreData(): GetExploreDataResponse

  /**
   * Search large assets
   */
  public suspend fun searchLargeAssets(
    albumIds: List<String>? = null,
    city: String? = null,
    country: String? = null,
    createdAfter: String? = null,
    createdBefore: String? = null,
    isEncoded: Boolean? = null,
    isFavorite: Boolean? = null,
    isMotion: Boolean? = null,
    isNotInAlbum: Boolean? = null,
    isOffline: Boolean? = null,
    lensModel: String? = null,
    libraryId: String? = null,
    make: String? = null,
    minFileSize: Long? = null,
    model: String? = null,
    ocr: String? = null,
    personIds: List<String>? = null,
    rating: Long? = null,
    size: Long? = 250,
    state: String? = null,
    tagIds: List<String>? = null,
    takenAfter: String? = null,
    takenBefore: String? = null,
    trashedAfter: String? = null,
    trashedBefore: String? = null,
    type: AssetTypeEnum? = null,
    updatedAfter: String? = null,
    updatedBefore: String? = null,
    visibility: AssetVisibility? = null,
    withDeleted: Boolean? = null,
    withExif: Boolean? = null,
  ): SearchLargeAssetsResponse

  /**
   * Search assets by metadata
   */
  public suspend fun searchAssets(
    request: MetadataSearchDto,
    key: String? = null,
    slug: String? = null,
  ): SearchAssetsResponse

  /**
   * Search people
   */
  public suspend fun searchPerson(name: String, withHidden: Boolean? = null): SearchPersonResponse

  /**
   * Search places
   */
  public suspend fun searchPlaces(name: String): SearchPlacesResponse

  /**
   * Search random assets
   */
  public suspend fun searchRandom(request: RandomSearchDto): SearchRandomResponse

  /**
   * Smart asset search
   */
  public suspend fun searchSmart(request: SmartSearchDto): SearchSmartResponse

  /**
   * Search asset statistics
   */
  public suspend fun searchAssetStatistics(request: StatisticsSearchDto): SearchAssetStatisticsResponse

  /**
   * Retrieve search suggestions
   */
  public suspend fun getSearchSuggestions(
    country: String? = null,
    includeNull: Boolean? = null,
    lensModel: String? = null,
    make: String? = null,
    model: String? = null,
    state: String? = null,
    type: SearchSuggestionType,
  ): GetSearchSuggestionsResponse

  @Serializable
  public sealed class GetAssetsByCityResponse : OperationResponse<List<AssetResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAssetsByCityResponseSuccess(
    override val body: List<AssetResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetsByCityResponse(),
      OperationResponseSuccess<List<AssetResponseDto>>

  @Serializable
  public data class GetAssetsByCityResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetsByCityResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetExploreDataResponse : OperationResponse<List<SearchExploreResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetExploreDataResponseSuccess(
    override val body: List<SearchExploreResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetExploreDataResponse(),
      OperationResponseSuccess<List<SearchExploreResponseDto>>

  @Serializable
  public data class GetExploreDataResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetExploreDataResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SearchLargeAssetsResponse : OperationResponse<List<AssetResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchLargeAssetsResponseSuccess(
    override val body: List<AssetResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchLargeAssetsResponse(),
      OperationResponseSuccess<List<AssetResponseDto>>

  @Serializable
  public data class SearchLargeAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchLargeAssetsResponse(),
      OperationResponseUnknownFailure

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
  public sealed class SearchPersonResponse : OperationResponse<List<PersonResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchPersonResponseSuccess(
    override val body: List<PersonResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPersonResponse(),
      OperationResponseSuccess<List<PersonResponseDto>>

  @Serializable
  public data class SearchPersonResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPersonResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SearchPlacesResponse : OperationResponse<List<PlacesResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchPlacesResponseSuccess(
    override val body: List<PlacesResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPlacesResponse(),
      OperationResponseSuccess<List<PlacesResponseDto>>

  @Serializable
  public data class SearchPlacesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPlacesResponse(),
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
  public sealed class SearchSmartResponse : OperationResponse<SearchResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchSmartResponseSuccess(
    override val body: SearchResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchSmartResponse(),
      OperationResponseSuccess<SearchResponseDto>

  @Serializable
  public data class SearchSmartResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchSmartResponse(),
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

  @Serializable
  public sealed class GetSearchSuggestionsResponse : OperationResponse<List<String>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSearchSuggestionsResponseSuccess(
    override val body: List<String>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSearchSuggestionsResponse(),
      OperationResponseSuccess<List<String>>

  @Serializable
  public data class GetSearchSuggestionsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSearchSuggestionsResponse(),
      OperationResponseUnknownFailure
}

public fun SearchClient(configuration: ClientConfiguration = defaultClientConfiguration): SearchClient = DefaultSearchClient(configuration)

public class DefaultSearchClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : SearchClient {
  override suspend fun getAssetsByCity(): SearchClient.GetAssetsByCityResponse {
    try {
      val response = configuration.client.`get`("search/cities") {
      }
      return when (response.status.value) {
        200 -> SearchClient.GetAssetsByCityResponseSuccess(response.body<List<AssetResponseDto>>(), response.headers)
        else -> SearchClient.GetAssetsByCityResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SearchClient.GetAssetsByCityResponseUnknownFailure(500)
    }
  }

  override suspend fun getExploreData(): SearchClient.GetExploreDataResponse {
    try {
      val response = configuration.client.`get`("search/explore") {
      }
      return when (response.status.value) {
        200 -> SearchClient.GetExploreDataResponseSuccess(response.body<List<SearchExploreResponseDto>>(), response.headers)
        else -> SearchClient.GetExploreDataResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SearchClient.GetExploreDataResponseUnknownFailure(500)
    }
  }

  override suspend fun searchLargeAssets(
    albumIds: List<String>?,
    city: String?,
    country: String?,
    createdAfter: String?,
    createdBefore: String?,
    isEncoded: Boolean?,
    isFavorite: Boolean?,
    isMotion: Boolean?,
    isNotInAlbum: Boolean?,
    isOffline: Boolean?,
    lensModel: String?,
    libraryId: String?,
    make: String?,
    minFileSize: Long?,
    model: String?,
    ocr: String?,
    personIds: List<String>?,
    rating: Long?,
    size: Long?,
    state: String?,
    tagIds: List<String>?,
    takenAfter: String?,
    takenBefore: String?,
    trashedAfter: String?,
    trashedBefore: String?,
    type: AssetTypeEnum?,
    updatedAfter: String?,
    updatedBefore: String?,
    visibility: AssetVisibility?,
    withDeleted: Boolean?,
    withExif: Boolean?,
  ): SearchClient.SearchLargeAssetsResponse {
    try {
      val response = configuration.client.post("search/large-assets") {
        url {
          if (albumIds != null) {
            parameters.appendAll("albumIds", albumIds)
          }
          if (city != null) {
            parameters.append("city", city)
          }
          if (country != null) {
            parameters.append("country", country)
          }
          if (createdAfter != null) {
            parameters.append("createdAfter", createdAfter)
          }
          if (createdBefore != null) {
            parameters.append("createdBefore", createdBefore)
          }
          if (isEncoded != null) {
            parameters.append("isEncoded", isEncoded.toString())
          }
          if (isFavorite != null) {
            parameters.append("isFavorite", isFavorite.toString())
          }
          if (isMotion != null) {
            parameters.append("isMotion", isMotion.toString())
          }
          if (isNotInAlbum != null) {
            parameters.append("isNotInAlbum", isNotInAlbum.toString())
          }
          if (isOffline != null) {
            parameters.append("isOffline", isOffline.toString())
          }
          if (lensModel != null) {
            parameters.append("lensModel", lensModel)
          }
          if (libraryId != null) {
            parameters.append("libraryId", libraryId)
          }
          if (make != null) {
            parameters.append("make", make)
          }
          if (minFileSize != null) {
            parameters.append("minFileSize", minFileSize.toString())
          }
          if (model != null) {
            parameters.append("model", model)
          }
          if (ocr != null) {
            parameters.append("ocr", ocr)
          }
          if (personIds != null) {
            parameters.appendAll("personIds", personIds)
          }
          if (rating != null) {
            parameters.append("rating", rating.toString())
          }
          if (size != null) {
            parameters.append("size", size.toString())
          }
          if (state != null) {
            parameters.append("state", state)
          }
          if (tagIds != null) {
            parameters.appendAll("tagIds", tagIds)
          }
          if (takenAfter != null) {
            parameters.append("takenAfter", takenAfter)
          }
          if (takenBefore != null) {
            parameters.append("takenBefore", takenBefore)
          }
          if (trashedAfter != null) {
            parameters.append("trashedAfter", trashedAfter)
          }
          if (trashedBefore != null) {
            parameters.append("trashedBefore", trashedBefore)
          }
          if (type != null) {
            parameters.append("type", type.serialName())
          }
          if (updatedAfter != null) {
            parameters.append("updatedAfter", updatedAfter)
          }
          if (updatedBefore != null) {
            parameters.append("updatedBefore", updatedBefore)
          }
          if (visibility != null) {
            parameters.append("visibility", visibility.serialName())
          }
          if (withDeleted != null) {
            parameters.append("withDeleted", withDeleted.toString())
          }
          if (withExif != null) {
            parameters.append("withExif", withExif.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> SearchClient.SearchLargeAssetsResponseSuccess(response.body<List<AssetResponseDto>>(), response.headers)
        else -> SearchClient.SearchLargeAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SearchClient.SearchLargeAssetsResponseUnknownFailure(500)
    }
  }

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

  override suspend fun searchPerson(name: String, withHidden: Boolean?): SearchClient.SearchPersonResponse {
    try {
      val response = configuration.client.`get`("search/person") {
        url {
          parameters.append("name", name)
          if (withHidden != null) {
            parameters.append("withHidden", withHidden.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> SearchClient.SearchPersonResponseSuccess(response.body<List<PersonResponseDto>>(), response.headers)
        else -> SearchClient.SearchPersonResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SearchClient.SearchPersonResponseUnknownFailure(500)
    }
  }

  override suspend fun searchPlaces(name: String): SearchClient.SearchPlacesResponse {
    try {
      val response = configuration.client.`get`("search/places") {
        url {
          parameters.append("name", name)
        }
      }
      return when (response.status.value) {
        200 -> SearchClient.SearchPlacesResponseSuccess(response.body<List<PlacesResponseDto>>(), response.headers)
        else -> SearchClient.SearchPlacesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SearchClient.SearchPlacesResponseUnknownFailure(500)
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

  override suspend fun searchSmart(request: SmartSearchDto): SearchClient.SearchSmartResponse {
    try {
      val response = configuration.client.post("search/smart") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> SearchClient.SearchSmartResponseSuccess(response.body<SearchResponseDto>(), response.headers)
        else -> SearchClient.SearchSmartResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SearchClient.SearchSmartResponseUnknownFailure(500)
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

  override suspend fun getSearchSuggestions(
    country: String?,
    includeNull: Boolean?,
    lensModel: String?,
    make: String?,
    model: String?,
    state: String?,
    type: SearchSuggestionType,
  ): SearchClient.GetSearchSuggestionsResponse {
    try {
      val response = configuration.client.`get`("search/suggestions") {
        url {
          if (country != null) {
            parameters.append("country", country)
          }
          if (includeNull != null) {
            parameters.append("includeNull", includeNull.toString())
          }
          if (lensModel != null) {
            parameters.append("lensModel", lensModel)
          }
          if (make != null) {
            parameters.append("make", make)
          }
          if (model != null) {
            parameters.append("model", model)
          }
          if (state != null) {
            parameters.append("state", state)
          }
          parameters.append("type", type.serialName())
        }
      }
      return when (response.status.value) {
        200 -> SearchClient.GetSearchSuggestionsResponseSuccess(response.body<List<String>>(), response.headers)
        else -> SearchClient.GetSearchSuggestionsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SearchClient.GetSearchSuggestionsResponseUnknownFailure(500)
    }
  }
}
