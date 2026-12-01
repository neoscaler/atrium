package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetOrder
import app.atrium.`data`.immich.api.model.AssetOrderBy
import app.atrium.`data`.immich.api.model.AssetVisibility
import app.atrium.`data`.immich.api.model.TimeBucketAssetResponseDto
import app.atrium.`data`.immich.api.model.TimeBucketsResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface TimelineClient {
  /**
   * Get time bucket
   */
  public suspend fun getTimeBucket(
    albumId: String? = null,
    bbox: String? = null,
    hasCoordinates: Boolean? = null,
    isFavorite: Boolean? = null,
    isTrashed: Boolean? = null,
    key: String? = null,
    order: AssetOrder? = null,
    orderBy: AssetOrderBy? = null,
    personId: String? = null,
    slug: String? = null,
    tagId: String? = null,
    timeBucket: String,
    userId: String? = null,
    visibility: AssetVisibility? = null,
    withCoordinates: Boolean? = null,
    withPartners: Boolean? = null,
    withStacked: Boolean? = null,
  ): GetTimeBucketResponse

  /**
   * Get time buckets
   */
  public suspend fun getTimeBuckets(
    albumId: String? = null,
    bbox: String? = null,
    hasCoordinates: Boolean? = null,
    isFavorite: Boolean? = null,
    isTrashed: Boolean? = null,
    key: String? = null,
    order: AssetOrder? = null,
    orderBy: AssetOrderBy? = null,
    personId: String? = null,
    slug: String? = null,
    tagId: String? = null,
    userId: String? = null,
    visibility: AssetVisibility? = null,
    withCoordinates: Boolean? = null,
    withPartners: Boolean? = null,
    withStacked: Boolean? = null,
  ): GetTimeBucketsResponse

  @Serializable
  public sealed class GetTimeBucketResponse : OperationResponse<TimeBucketAssetResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTimeBucketResponseSuccess(
    override val body: TimeBucketAssetResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimeBucketResponse(),
      OperationResponseSuccess<TimeBucketAssetResponseDto>

  @Serializable
  public data class GetTimeBucketResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimeBucketResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetTimeBucketsResponse : OperationResponse<List<TimeBucketsResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTimeBucketsResponseSuccess(
    override val body: List<TimeBucketsResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimeBucketsResponse(),
      OperationResponseSuccess<List<TimeBucketsResponseDto>>

  @Serializable
  public data class GetTimeBucketsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimeBucketsResponse(),
      OperationResponseUnknownFailure
}

public fun TimelineClient(configuration: ClientConfiguration = defaultClientConfiguration): TimelineClient = DefaultTimelineClient(configuration)

public class DefaultTimelineClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : TimelineClient {
  override suspend fun getTimeBucket(
    albumId: String?,
    bbox: String?,
    hasCoordinates: Boolean?,
    isFavorite: Boolean?,
    isTrashed: Boolean?,
    key: String?,
    order: AssetOrder?,
    orderBy: AssetOrderBy?,
    personId: String?,
    slug: String?,
    tagId: String?,
    timeBucket: String,
    userId: String?,
    visibility: AssetVisibility?,
    withCoordinates: Boolean?,
    withPartners: Boolean?,
    withStacked: Boolean?,
  ): TimelineClient.GetTimeBucketResponse {
    try {
      val response = configuration.client.`get`("timeline/bucket") {
        url {
          if (albumId != null) {
            parameters.append("albumId", albumId)
          }
          if (bbox != null) {
            parameters.append("bbox", bbox)
          }
          if (hasCoordinates != null) {
            parameters.append("hasCoordinates", hasCoordinates.toString())
          }
          if (isFavorite != null) {
            parameters.append("isFavorite", isFavorite.toString())
          }
          if (isTrashed != null) {
            parameters.append("isTrashed", isTrashed.toString())
          }
          if (key != null) {
            parameters.append("key", key)
          }
          if (order != null) {
            parameters.append("order", order.serialName())
          }
          if (orderBy != null) {
            parameters.append("orderBy", orderBy.serialName())
          }
          if (personId != null) {
            parameters.append("personId", personId)
          }
          if (slug != null) {
            parameters.append("slug", slug)
          }
          if (tagId != null) {
            parameters.append("tagId", tagId)
          }
          parameters.append("timeBucket", timeBucket)
          if (userId != null) {
            parameters.append("userId", userId)
          }
          if (visibility != null) {
            parameters.append("visibility", visibility.serialName())
          }
          if (withCoordinates != null) {
            parameters.append("withCoordinates", withCoordinates.toString())
          }
          if (withPartners != null) {
            parameters.append("withPartners", withPartners.toString())
          }
          if (withStacked != null) {
            parameters.append("withStacked", withStacked.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> TimelineClient.GetTimeBucketResponseSuccess(response.body<TimeBucketAssetResponseDto>(), response.headers)
        else -> TimelineClient.GetTimeBucketResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TimelineClient.GetTimeBucketResponseUnknownFailure(500)
    }
  }

  override suspend fun getTimeBuckets(
    albumId: String?,
    bbox: String?,
    hasCoordinates: Boolean?,
    isFavorite: Boolean?,
    isTrashed: Boolean?,
    key: String?,
    order: AssetOrder?,
    orderBy: AssetOrderBy?,
    personId: String?,
    slug: String?,
    tagId: String?,
    userId: String?,
    visibility: AssetVisibility?,
    withCoordinates: Boolean?,
    withPartners: Boolean?,
    withStacked: Boolean?,
  ): TimelineClient.GetTimeBucketsResponse {
    try {
      val response = configuration.client.`get`("timeline/buckets") {
        url {
          if (albumId != null) {
            parameters.append("albumId", albumId)
          }
          if (bbox != null) {
            parameters.append("bbox", bbox)
          }
          if (hasCoordinates != null) {
            parameters.append("hasCoordinates", hasCoordinates.toString())
          }
          if (isFavorite != null) {
            parameters.append("isFavorite", isFavorite.toString())
          }
          if (isTrashed != null) {
            parameters.append("isTrashed", isTrashed.toString())
          }
          if (key != null) {
            parameters.append("key", key)
          }
          if (order != null) {
            parameters.append("order", order.serialName())
          }
          if (orderBy != null) {
            parameters.append("orderBy", orderBy.serialName())
          }
          if (personId != null) {
            parameters.append("personId", personId)
          }
          if (slug != null) {
            parameters.append("slug", slug)
          }
          if (tagId != null) {
            parameters.append("tagId", tagId)
          }
          if (userId != null) {
            parameters.append("userId", userId)
          }
          if (visibility != null) {
            parameters.append("visibility", visibility.serialName())
          }
          if (withCoordinates != null) {
            parameters.append("withCoordinates", withCoordinates.toString())
          }
          if (withPartners != null) {
            parameters.append("withPartners", withPartners.toString())
          }
          if (withStacked != null) {
            parameters.append("withStacked", withStacked.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> TimelineClient.GetTimeBucketsResponseSuccess(response.body<List<TimeBucketsResponseDto>>(), response.headers)
        else -> TimelineClient.GetTimeBucketsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TimelineClient.GetTimeBucketsResponseUnknownFailure(500)
    }
  }
}
