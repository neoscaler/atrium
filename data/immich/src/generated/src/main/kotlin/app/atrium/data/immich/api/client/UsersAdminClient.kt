package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetStatsResponseDto
import app.atrium.`data`.immich.api.model.AssetVisibility
import app.atrium.`data`.immich.api.model.CalendarHeatmapResponseDto
import app.atrium.`data`.immich.api.model.CalendarHeatmapType
import app.atrium.`data`.immich.api.model.SessionResponseDto
import app.atrium.`data`.immich.api.model.UserAdminCreateDto
import app.atrium.`data`.immich.api.model.UserAdminDeleteDto
import app.atrium.`data`.immich.api.model.UserAdminResponseDto
import app.atrium.`data`.immich.api.model.UserAdminUpdateDto
import app.atrium.`data`.immich.api.model.UserPreferencesResponseDto
import app.atrium.`data`.immich.api.model.UserPreferencesUpdateDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface UsersAdminClient {
  /**
   * Search users
   */
  public suspend fun searchUsersAdmin(id: String? = null, withDeleted: Boolean? = null): SearchUsersAdminResponse

  /**
   * Create a user
   */
  public suspend fun createUserAdmin(request: UserAdminCreateDto): CreateUserAdminResponse

  /**
   * Retrieve a user
   */
  public suspend fun getUserAdmin(id: String): GetUserAdminResponse

  /**
   * Update a user
   */
  public suspend fun updateUserAdmin(request: UserAdminUpdateDto, id: String): UpdateUserAdminResponse

  /**
   * Delete a user
   */
  public suspend fun deleteUserAdmin(request: UserAdminDeleteDto, id: String): DeleteUserAdminResponse

  /**
   * Retrieve calendar heatmap activity
   */
  public suspend fun getUserCalendarHeatmapAdmin(
    id: String,
    from: String? = null,
    to: String? = null,
    type: CalendarHeatmapType? = null,
  ): GetUserCalendarHeatmapAdminResponse

  /**
   * Retrieve user preferences
   */
  public suspend fun getUserPreferencesAdmin(id: String): GetUserPreferencesAdminResponse

  /**
   * Update user preferences
   */
  public suspend fun updateUserPreferencesAdmin(request: UserPreferencesUpdateDto, id: String): UpdateUserPreferencesAdminResponse

  /**
   * Restore a deleted user
   */
  public suspend fun restoreUserAdmin(id: String): RestoreUserAdminResponse

  /**
   * Retrieve user sessions
   */
  public suspend fun getUserSessionsAdmin(id: String): GetUserSessionsAdminResponse

  /**
   * Retrieve user statistics
   */
  public suspend fun getUserStatisticsAdmin(
    id: String,
    isFavorite: Boolean? = null,
    isTrashed: Boolean? = null,
    visibility: AssetVisibility? = null,
  ): GetUserStatisticsAdminResponse

  @Serializable
  public sealed class SearchUsersAdminResponse : OperationResponse<List<UserAdminResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchUsersAdminResponseSuccess(
    override val body: List<UserAdminResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchUsersAdminResponse(),
      OperationResponseSuccess<List<UserAdminResponseDto>>

  @Serializable
  public data class SearchUsersAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchUsersAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateUserAdminResponse : OperationResponse<UserAdminResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateUserAdminResponseSuccess(
    override val body: UserAdminResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateUserAdminResponse(),
      OperationResponseSuccess<UserAdminResponseDto>

  @Serializable
  public data class CreateUserAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateUserAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUserAdminResponse : OperationResponse<UserAdminResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUserAdminResponseSuccess(
    override val body: UserAdminResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserAdminResponse(),
      OperationResponseSuccess<UserAdminResponseDto>

  @Serializable
  public data class GetUserAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateUserAdminResponse : OperationResponse<UserAdminResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateUserAdminResponseSuccess(
    override val body: UserAdminResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateUserAdminResponse(),
      OperationResponseSuccess<UserAdminResponseDto>

  @Serializable
  public data class UpdateUserAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateUserAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteUserAdminResponse : OperationResponse<UserAdminResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteUserAdminResponseSuccess(
    override val body: UserAdminResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteUserAdminResponse(),
      OperationResponseSuccess<UserAdminResponseDto>

  @Serializable
  public data class DeleteUserAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteUserAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUserCalendarHeatmapAdminResponse : OperationResponse<CalendarHeatmapResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUserCalendarHeatmapAdminResponseSuccess(
    override val body: CalendarHeatmapResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserCalendarHeatmapAdminResponse(),
      OperationResponseSuccess<CalendarHeatmapResponseDto>

  @Serializable
  public data class GetUserCalendarHeatmapAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserCalendarHeatmapAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUserPreferencesAdminResponse : OperationResponse<UserPreferencesResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUserPreferencesAdminResponseSuccess(
    override val body: UserPreferencesResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserPreferencesAdminResponse(),
      OperationResponseSuccess<UserPreferencesResponseDto>

  @Serializable
  public data class GetUserPreferencesAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserPreferencesAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateUserPreferencesAdminResponse : OperationResponse<UserPreferencesResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateUserPreferencesAdminResponseSuccess(
    override val body: UserPreferencesResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateUserPreferencesAdminResponse(),
      OperationResponseSuccess<UserPreferencesResponseDto>

  @Serializable
  public data class UpdateUserPreferencesAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateUserPreferencesAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RestoreUserAdminResponse : OperationResponse<UserAdminResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RestoreUserAdminResponseSuccess(
    override val body: UserAdminResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RestoreUserAdminResponse(),
      OperationResponseSuccess<UserAdminResponseDto>

  @Serializable
  public data class RestoreUserAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RestoreUserAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUserSessionsAdminResponse : OperationResponse<List<SessionResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUserSessionsAdminResponseSuccess(
    override val body: List<SessionResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserSessionsAdminResponse(),
      OperationResponseSuccess<List<SessionResponseDto>>

  @Serializable
  public data class GetUserSessionsAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserSessionsAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUserStatisticsAdminResponse : OperationResponse<AssetStatsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUserStatisticsAdminResponseSuccess(
    override val body: AssetStatsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserStatisticsAdminResponse(),
      OperationResponseSuccess<AssetStatsResponseDto>

  @Serializable
  public data class GetUserStatisticsAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserStatisticsAdminResponse(),
      OperationResponseUnknownFailure
}

public fun UsersAdminClient(configuration: ClientConfiguration = defaultClientConfiguration): UsersAdminClient = DefaultUsersAdminClient(configuration)

public class DefaultUsersAdminClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : UsersAdminClient {
  override suspend fun searchUsersAdmin(id: String?, withDeleted: Boolean?): UsersAdminClient.SearchUsersAdminResponse {
    try {
      val response = configuration.client.`get`("admin/users") {
        url {
          if (id != null) {
            parameters.append("id", id)
          }
          if (withDeleted != null) {
            parameters.append("withDeleted", withDeleted.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> UsersAdminClient.SearchUsersAdminResponseSuccess(response.body<List<UserAdminResponseDto>>(), response.headers)
        else -> UsersAdminClient.SearchUsersAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersAdminClient.SearchUsersAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun createUserAdmin(request: UserAdminCreateDto): UsersAdminClient.CreateUserAdminResponse {
    try {
      val response = configuration.client.post("admin/users") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> UsersAdminClient.CreateUserAdminResponseSuccess(response.body<UserAdminResponseDto>(), response.headers)
        else -> UsersAdminClient.CreateUserAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersAdminClient.CreateUserAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun getUserAdmin(id: String): UsersAdminClient.GetUserAdminResponse {
    try {
      val response = configuration.client.`get`("admin/users/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> UsersAdminClient.GetUserAdminResponseSuccess(response.body<UserAdminResponseDto>(), response.headers)
        else -> UsersAdminClient.GetUserAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersAdminClient.GetUserAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun updateUserAdmin(request: UserAdminUpdateDto, id: String): UsersAdminClient.UpdateUserAdminResponse {
    try {
      val response = configuration.client.put("admin/users/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> UsersAdminClient.UpdateUserAdminResponseSuccess(response.body<UserAdminResponseDto>(), response.headers)
        else -> UsersAdminClient.UpdateUserAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersAdminClient.UpdateUserAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteUserAdmin(request: UserAdminDeleteDto, id: String): UsersAdminClient.DeleteUserAdminResponse {
    try {
      val response = configuration.client.delete("admin/users/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> UsersAdminClient.DeleteUserAdminResponseSuccess(response.body<UserAdminResponseDto>(), response.headers)
        else -> UsersAdminClient.DeleteUserAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersAdminClient.DeleteUserAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun getUserCalendarHeatmapAdmin(
    id: String,
    from: String?,
    to: String?,
    type: CalendarHeatmapType?,
  ): UsersAdminClient.GetUserCalendarHeatmapAdminResponse {
    try {
      val response = configuration.client.`get`("admin/users/{id}/calendar-heatmap".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        url {
          if (from != null) {
            parameters.append("from", from)
          }
          if (to != null) {
            parameters.append("to", to)
          }
          if (type != null) {
            parameters.append("type", type.serialName())
          }
        }
      }
      return when (response.status.value) {
        200 -> UsersAdminClient.GetUserCalendarHeatmapAdminResponseSuccess(response.body<CalendarHeatmapResponseDto>(), response.headers)
        else -> UsersAdminClient.GetUserCalendarHeatmapAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersAdminClient.GetUserCalendarHeatmapAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun getUserPreferencesAdmin(id: String): UsersAdminClient.GetUserPreferencesAdminResponse {
    try {
      val response = configuration.client.`get`("admin/users/{id}/preferences".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> UsersAdminClient.GetUserPreferencesAdminResponseSuccess(response.body<UserPreferencesResponseDto>(), response.headers)
        else -> UsersAdminClient.GetUserPreferencesAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersAdminClient.GetUserPreferencesAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun updateUserPreferencesAdmin(request: UserPreferencesUpdateDto, id: String): UsersAdminClient.UpdateUserPreferencesAdminResponse {
    try {
      val response = configuration.client.put("admin/users/{id}/preferences".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> UsersAdminClient.UpdateUserPreferencesAdminResponseSuccess(response.body<UserPreferencesResponseDto>(), response.headers)
        else -> UsersAdminClient.UpdateUserPreferencesAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersAdminClient.UpdateUserPreferencesAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun restoreUserAdmin(id: String): UsersAdminClient.RestoreUserAdminResponse {
    try {
      val response = configuration.client.post("admin/users/{id}/restore".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> UsersAdminClient.RestoreUserAdminResponseSuccess(response.body<UserAdminResponseDto>(), response.headers)
        else -> UsersAdminClient.RestoreUserAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersAdminClient.RestoreUserAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun getUserSessionsAdmin(id: String): UsersAdminClient.GetUserSessionsAdminResponse {
    try {
      val response = configuration.client.`get`("admin/users/{id}/sessions".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> UsersAdminClient.GetUserSessionsAdminResponseSuccess(response.body<List<SessionResponseDto>>(), response.headers)
        else -> UsersAdminClient.GetUserSessionsAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersAdminClient.GetUserSessionsAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun getUserStatisticsAdmin(
    id: String,
    isFavorite: Boolean?,
    isTrashed: Boolean?,
    visibility: AssetVisibility?,
  ): UsersAdminClient.GetUserStatisticsAdminResponse {
    try {
      val response = configuration.client.`get`("admin/users/{id}/statistics".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        url {
          if (isFavorite != null) {
            parameters.append("isFavorite", isFavorite.toString())
          }
          if (isTrashed != null) {
            parameters.append("isTrashed", isTrashed.toString())
          }
          if (visibility != null) {
            parameters.append("visibility", visibility.serialName())
          }
        }
      }
      return when (response.status.value) {
        200 -> UsersAdminClient.GetUserStatisticsAdminResponseSuccess(response.body<AssetStatsResponseDto>(), response.headers)
        else -> UsersAdminClient.GetUserStatisticsAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersAdminClient.GetUserStatisticsAdminResponseUnknownFailure(500)
    }
  }
}
