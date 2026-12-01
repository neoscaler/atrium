package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.ActivityCreateDto
import app.atrium.`data`.immich.api.model.ActivityResponseDto
import app.atrium.`data`.immich.api.model.ActivityStatisticsResponseDto
import app.atrium.`data`.immich.api.model.ReactionLevel
import app.atrium.`data`.immich.api.model.ReactionType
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

public interface ActivitiesClient {
  /**
   * List all activities
   */
  public suspend fun getActivities(
    albumId: String,
    assetId: String? = null,
    level: ReactionLevel? = null,
    type: ReactionType? = null,
    userId: String? = null,
  ): GetActivitiesResponse

  /**
   * Create an activity
   */
  public suspend fun createActivity(request: ActivityCreateDto): CreateActivityResponse

  /**
   * Retrieve activity statistics
   */
  public suspend fun getActivityStatistics(albumId: String, assetId: String? = null): GetActivityStatisticsResponse

  /**
   * Delete an activity
   */
  public suspend fun deleteActivity(id: String): DeleteActivityResponse

  @Serializable
  public sealed class GetActivitiesResponse : OperationResponse<List<ActivityResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetActivitiesResponseSuccess(
    override val body: List<ActivityResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetActivitiesResponse(),
      OperationResponseSuccess<List<ActivityResponseDto>>

  @Serializable
  public data class GetActivitiesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetActivitiesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateActivityResponse : OperationResponse<ActivityResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateActivityResponseSuccess(
    override val body: ActivityResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateActivityResponse(),
      OperationResponseSuccess<ActivityResponseDto>

  @Serializable
  public data class CreateActivityResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateActivityResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetActivityStatisticsResponse : OperationResponse<ActivityStatisticsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetActivityStatisticsResponseSuccess(
    override val body: ActivityStatisticsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetActivityStatisticsResponse(),
      OperationResponseSuccess<ActivityStatisticsResponseDto>

  @Serializable
  public data class GetActivityStatisticsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetActivityStatisticsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteActivityResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteActivityResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteActivityResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteActivityResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteActivityResponse(),
      OperationResponseUnknownFailure
}

public fun ActivitiesClient(configuration: ClientConfiguration = defaultClientConfiguration): ActivitiesClient = DefaultActivitiesClient(configuration)

public class DefaultActivitiesClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ActivitiesClient {
  override suspend fun getActivities(
    albumId: String,
    assetId: String?,
    level: ReactionLevel?,
    type: ReactionType?,
    userId: String?,
  ): ActivitiesClient.GetActivitiesResponse {
    try {
      val response = configuration.client.`get`("activities") {
        url {
          parameters.append("albumId", albumId)
          if (assetId != null) {
            parameters.append("assetId", assetId)
          }
          if (level != null) {
            parameters.append("level", level.serialName())
          }
          if (type != null) {
            parameters.append("type", type.serialName())
          }
          if (userId != null) {
            parameters.append("userId", userId)
          }
        }
      }
      return when (response.status.value) {
        200 -> ActivitiesClient.GetActivitiesResponseSuccess(response.body<List<ActivityResponseDto>>(), response.headers)
        else -> ActivitiesClient.GetActivitiesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ActivitiesClient.GetActivitiesResponseUnknownFailure(500)
    }
  }

  override suspend fun createActivity(request: ActivityCreateDto): ActivitiesClient.CreateActivityResponse {
    try {
      val response = configuration.client.post("activities") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> ActivitiesClient.CreateActivityResponseSuccess(response.body<ActivityResponseDto>(), response.headers)
        else -> ActivitiesClient.CreateActivityResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ActivitiesClient.CreateActivityResponseUnknownFailure(500)
    }
  }

  override suspend fun getActivityStatistics(albumId: String, assetId: String?): ActivitiesClient.GetActivityStatisticsResponse {
    try {
      val response = configuration.client.`get`("activities/statistics") {
        url {
          parameters.append("albumId", albumId)
          if (assetId != null) {
            parameters.append("assetId", assetId)
          }
        }
      }
      return when (response.status.value) {
        200 -> ActivitiesClient.GetActivityStatisticsResponseSuccess(response.body<ActivityStatisticsResponseDto>(), response.headers)
        else -> ActivitiesClient.GetActivityStatisticsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ActivitiesClient.GetActivityStatisticsResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteActivity(id: String): ActivitiesClient.DeleteActivityResponse {
    try {
      val response = configuration.client.delete("activities/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> ActivitiesClient.DeleteActivityResponseSuccess(response.headers)
        else -> ActivitiesClient.DeleteActivityResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ActivitiesClient.DeleteActivityResponseUnknownFailure(500)
    }
  }
}
