package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AdminConfigSmtpDto
import app.atrium.`data`.immich.api.model.EmailTemplate
import app.atrium.`data`.immich.api.model.NotificationCreateDto
import app.atrium.`data`.immich.api.model.NotificationDto
import app.atrium.`data`.immich.api.model.TemplateDto
import app.atrium.`data`.immich.api.model.TemplateResponseDto
import app.atrium.`data`.immich.api.model.TestEmailResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Int
import kotlin.String
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface NotificationsAdminClient {
  /**
   * Create a notification
   */
  public suspend fun createNotification(request: NotificationCreateDto): CreateNotificationResponse

  /**
   * Render email template
   */
  public suspend fun getNotificationTemplateAdmin(request: TemplateDto, name: String): GetNotificationTemplateAdminResponse

  /**
   * Preview email template
   */
  public suspend fun previewNotificationTemplateAdmin(request: TemplateDto, name: EmailTemplate): PreviewNotificationTemplateAdminResponse

  /**
   * Send test email
   */
  public suspend fun sendTestEmailAdmin(request: AdminConfigSmtpDto): SendTestEmailAdminResponse

  @Serializable
  public sealed class CreateNotificationResponse : OperationResponse<NotificationDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateNotificationResponseSuccess(
    override val body: NotificationDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationResponse(),
      OperationResponseSuccess<NotificationDto>

  @Serializable
  public data class CreateNotificationResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetNotificationTemplateAdminResponse : OperationResponse<TemplateResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNotificationTemplateAdminResponseSuccess(
    override val body: TemplateResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationTemplateAdminResponse(),
      OperationResponseSuccess<TemplateResponseDto>

  @Serializable
  public data class GetNotificationTemplateAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationTemplateAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class PreviewNotificationTemplateAdminResponse : OperationResponse<String> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PreviewNotificationTemplateAdminResponseSuccess(
    override val body: String,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PreviewNotificationTemplateAdminResponse(),
      OperationResponseSuccess<String>

  @Serializable
  public data class PreviewNotificationTemplateAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PreviewNotificationTemplateAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SendTestEmailAdminResponse : OperationResponse<TestEmailResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SendTestEmailAdminResponseSuccess(
    override val body: TestEmailResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendTestEmailAdminResponse(),
      OperationResponseSuccess<TestEmailResponseDto>

  @Serializable
  public data class SendTestEmailAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendTestEmailAdminResponse(),
      OperationResponseUnknownFailure
}

public fun NotificationsAdminClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsAdminClient = DefaultNotificationsAdminClient(configuration)

public class DefaultNotificationsAdminClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsAdminClient {
  override suspend fun createNotification(request: NotificationCreateDto): NotificationsAdminClient.CreateNotificationResponse {
    try {
      val response = configuration.client.post("admin/notifications") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> NotificationsAdminClient.CreateNotificationResponseSuccess(response.body<NotificationDto>(), response.headers)
        else -> NotificationsAdminClient.CreateNotificationResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsAdminClient.CreateNotificationResponseUnknownFailure(500)
    }
  }

  override suspend fun getNotificationTemplateAdmin(request: TemplateDto, name: String): NotificationsAdminClient.GetNotificationTemplateAdminResponse {
    try {
      val response = configuration.client.post("admin/notifications/templates/{name}".replace("/{name}", "/${name.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> NotificationsAdminClient.GetNotificationTemplateAdminResponseSuccess(response.body<TemplateResponseDto>(), response.headers)
        else -> NotificationsAdminClient.GetNotificationTemplateAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsAdminClient.GetNotificationTemplateAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun previewNotificationTemplateAdmin(request: TemplateDto, name: EmailTemplate): NotificationsAdminClient.PreviewNotificationTemplateAdminResponse {
    try {
      val response = configuration.client.post("admin/notifications/templates/{name}/preview".replace("/{name}", "/${name.serialName().encodeURLPathPart()}")) {
        accept(ContentType.parse("text/html"))
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> NotificationsAdminClient.PreviewNotificationTemplateAdminResponseSuccess(response.body<String>(), response.headers)
        else -> NotificationsAdminClient.PreviewNotificationTemplateAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsAdminClient.PreviewNotificationTemplateAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun sendTestEmailAdmin(request: AdminConfigSmtpDto): NotificationsAdminClient.SendTestEmailAdminResponse {
    try {
      val response = configuration.client.post("admin/notifications/test-email") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> NotificationsAdminClient.SendTestEmailAdminResponseSuccess(response.body<TestEmailResponseDto>(), response.headers)
        else -> NotificationsAdminClient.SendTestEmailAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsAdminClient.SendTestEmailAdminResponseUnknownFailure(500)
    }
  }
}
