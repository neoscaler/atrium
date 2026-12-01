package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.NotificationDeleteAllDto
import app.atrium.`data`.immich.api.model.NotificationDto
import app.atrium.`data`.immich.api.model.NotificationLevel
import app.atrium.`data`.immich.api.model.NotificationType
import app.atrium.`data`.immich.api.model.NotificationUpdateAllDto
import app.atrium.`data`.immich.api.model.NotificationUpdateDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface NotificationsClient {
  /**
   * Retrieve notifications
   */
  public suspend fun getNotifications(
    id: String? = null,
    level: NotificationLevel? = null,
    type: NotificationType? = null,
    unread: Boolean? = null,
  ): GetNotificationsResponse

  /**
   * Update notifications
   */
  public suspend fun updateNotifications(request: NotificationUpdateAllDto): UpdateNotificationsResponse

  /**
   * Delete notifications
   */
  public suspend fun deleteNotifications(request: NotificationDeleteAllDto): DeleteNotificationsResponse

  /**
   * Get a notification
   */
  public suspend fun getNotification(id: String): GetNotificationResponse

  /**
   * Update a notification
   */
  public suspend fun updateNotification(request: NotificationUpdateDto, id: String): UpdateNotificationResponse

  /**
   * Delete a notification
   */
  public suspend fun deleteNotification(id: String): DeleteNotificationResponse

  @Serializable
  public sealed class GetNotificationsResponse : OperationResponse<List<NotificationDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNotificationsResponseSuccess(
    override val body: List<NotificationDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationsResponse(),
      OperationResponseSuccess<List<NotificationDto>>

  @Serializable
  public data class GetNotificationsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateNotificationsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateNotificationsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateNotificationsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateNotificationsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateNotificationsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteNotificationsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteNotificationsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteNotificationsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteNotificationsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteNotificationsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetNotificationResponse : OperationResponse<NotificationDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNotificationResponseSuccess(
    override val body: NotificationDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationResponse(),
      OperationResponseSuccess<NotificationDto>

  @Serializable
  public data class GetNotificationResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateNotificationResponse : OperationResponse<NotificationDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateNotificationResponseSuccess(
    override val body: NotificationDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateNotificationResponse(),
      OperationResponseSuccess<NotificationDto>

  @Serializable
  public data class UpdateNotificationResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateNotificationResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteNotificationResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteNotificationResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteNotificationResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteNotificationResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteNotificationResponse(),
      OperationResponseUnknownFailure
}

public fun NotificationsClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsClient = DefaultNotificationsClient(configuration)

public class DefaultNotificationsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsClient {
  override suspend fun getNotifications(
    id: String?,
    level: NotificationLevel?,
    type: NotificationType?,
    unread: Boolean?,
  ): NotificationsClient.GetNotificationsResponse {
    try {
      val response = configuration.client.`get`("notifications") {
        url {
          if (id != null) {
            parameters.append("id", id)
          }
          if (level != null) {
            parameters.append("level", level.serialName())
          }
          if (type != null) {
            parameters.append("type", type.serialName())
          }
          if (unread != null) {
            parameters.append("unread", unread.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> NotificationsClient.GetNotificationsResponseSuccess(response.body<List<NotificationDto>>(), response.headers)
        else -> NotificationsClient.GetNotificationsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsClient.GetNotificationsResponseUnknownFailure(500)
    }
  }

  override suspend fun updateNotifications(request: NotificationUpdateAllDto): NotificationsClient.UpdateNotificationsResponse {
    try {
      val response = configuration.client.put("notifications") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> NotificationsClient.UpdateNotificationsResponseSuccess(response.headers)
        else -> NotificationsClient.UpdateNotificationsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsClient.UpdateNotificationsResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteNotifications(request: NotificationDeleteAllDto): NotificationsClient.DeleteNotificationsResponse {
    try {
      val response = configuration.client.delete("notifications") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> NotificationsClient.DeleteNotificationsResponseSuccess(response.headers)
        else -> NotificationsClient.DeleteNotificationsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsClient.DeleteNotificationsResponseUnknownFailure(500)
    }
  }

  override suspend fun getNotification(id: String): NotificationsClient.GetNotificationResponse {
    try {
      val response = configuration.client.`get`("notifications/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> NotificationsClient.GetNotificationResponseSuccess(response.body<NotificationDto>(), response.headers)
        else -> NotificationsClient.GetNotificationResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsClient.GetNotificationResponseUnknownFailure(500)
    }
  }

  override suspend fun updateNotification(request: NotificationUpdateDto, id: String): NotificationsClient.UpdateNotificationResponse {
    try {
      val response = configuration.client.put("notifications/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> NotificationsClient.UpdateNotificationResponseSuccess(response.body<NotificationDto>(), response.headers)
        else -> NotificationsClient.UpdateNotificationResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsClient.UpdateNotificationResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteNotification(id: String): NotificationsClient.DeleteNotificationResponse {
    try {
      val response = configuration.client.delete("notifications/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> NotificationsClient.DeleteNotificationResponseSuccess(response.headers)
        else -> NotificationsClient.DeleteNotificationResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsClient.DeleteNotificationResponseUnknownFailure(500)
    }
  }
}
