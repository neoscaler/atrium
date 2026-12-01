package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.DatabaseBackupDeleteDto
import app.atrium.`data`.immich.api.model.DatabaseBackupListResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.delete
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.ByteArray
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface DatabaseBackupsAdminClient {
  /**
   * List database backups
   */
  public suspend fun listDatabaseBackups(): ListDatabaseBackupsResponse

  /**
   * Delete database backup
   */
  public suspend fun deleteDatabaseBackup(request: DatabaseBackupDeleteDto): DeleteDatabaseBackupResponse

  /**
   * Start database backup restore flow
   */
  public suspend fun startDatabaseRestoreFlow(): StartDatabaseRestoreFlowResponse

  /**
   * Upload database backup
   */
  public suspend fun uploadDatabaseBackup(form: UploadDatabaseBackupForm): UploadDatabaseBackupResponse

  /**
   * Download database backup
   */
  public suspend fun downloadDatabaseBackup(filename: String): DownloadDatabaseBackupResponse

  @Serializable
  public sealed class ListDatabaseBackupsResponse : OperationResponse<DatabaseBackupListResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListDatabaseBackupsResponseSuccess(
    override val body: DatabaseBackupListResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListDatabaseBackupsResponse(),
      OperationResponseSuccess<DatabaseBackupListResponseDto>

  @Serializable
  public data class ListDatabaseBackupsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListDatabaseBackupsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteDatabaseBackupResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteDatabaseBackupResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteDatabaseBackupResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteDatabaseBackupResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteDatabaseBackupResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class StartDatabaseRestoreFlowResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class StartDatabaseRestoreFlowResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : StartDatabaseRestoreFlowResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class StartDatabaseRestoreFlowResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : StartDatabaseRestoreFlowResponse(),
      OperationResponseUnknownFailure

  public data class UploadDatabaseBackupForm(
    public val `file`: UploadDatabaseBackupFormFile? = null,
  )

  public data class UploadDatabaseBackupFormFile(
    public val bytes: ByteArray,
    public val contentType: ContentType,
    public val filename: String = "upload",
  )

  @Serializable
  public sealed class UploadDatabaseBackupResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UploadDatabaseBackupResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadDatabaseBackupResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UploadDatabaseBackupResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadDatabaseBackupResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DownloadDatabaseBackupResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DownloadDatabaseBackupResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadDatabaseBackupResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class DownloadDatabaseBackupResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadDatabaseBackupResponse(),
      OperationResponseUnknownFailure
}

public fun DatabaseBackupsAdminClient(configuration: ClientConfiguration = defaultClientConfiguration): DatabaseBackupsAdminClient = DefaultDatabaseBackupsAdminClient(configuration)

public class DefaultDatabaseBackupsAdminClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : DatabaseBackupsAdminClient {
  override suspend fun listDatabaseBackups(): DatabaseBackupsAdminClient.ListDatabaseBackupsResponse {
    try {
      val response = configuration.client.`get`("admin/database-backups") {
      }
      return when (response.status.value) {
        200 -> DatabaseBackupsAdminClient.ListDatabaseBackupsResponseSuccess(response.body<DatabaseBackupListResponseDto>(), response.headers)
        else -> DatabaseBackupsAdminClient.ListDatabaseBackupsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DatabaseBackupsAdminClient.ListDatabaseBackupsResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteDatabaseBackup(request: DatabaseBackupDeleteDto): DatabaseBackupsAdminClient.DeleteDatabaseBackupResponse {
    try {
      val response = configuration.client.delete("admin/database-backups") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> DatabaseBackupsAdminClient.DeleteDatabaseBackupResponseSuccess(response.headers)
        else -> DatabaseBackupsAdminClient.DeleteDatabaseBackupResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DatabaseBackupsAdminClient.DeleteDatabaseBackupResponseUnknownFailure(500)
    }
  }

  override suspend fun startDatabaseRestoreFlow(): DatabaseBackupsAdminClient.StartDatabaseRestoreFlowResponse {
    try {
      val response = configuration.client.post("admin/database-backups/start-restore") {
      }
      return when (response.status.value) {
        201 -> DatabaseBackupsAdminClient.StartDatabaseRestoreFlowResponseSuccess(response.headers)
        else -> DatabaseBackupsAdminClient.StartDatabaseRestoreFlowResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DatabaseBackupsAdminClient.StartDatabaseRestoreFlowResponseUnknownFailure(500)
    }
  }

  override suspend fun uploadDatabaseBackup(form: DatabaseBackupsAdminClient.UploadDatabaseBackupForm): DatabaseBackupsAdminClient.UploadDatabaseBackupResponse {
    try {
      val response = configuration.client.post("admin/database-backups/upload") {
        setBody(MultiPartFormDataContent(formData {
        form.file?.let { value ->
          append("file", value.bytes, Headers.build {
            append(HttpHeaders.ContentType, value.contentType.toString())
            append(HttpHeaders.ContentDisposition, "form-data; name=\"file\"; filename=\"" + value.filename + "\"")
          })
        }
        }))
      }
      return when (response.status.value) {
        201 -> DatabaseBackupsAdminClient.UploadDatabaseBackupResponseSuccess(response.headers)
        else -> DatabaseBackupsAdminClient.UploadDatabaseBackupResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DatabaseBackupsAdminClient.UploadDatabaseBackupResponseUnknownFailure(500)
    }
  }

  override suspend fun downloadDatabaseBackup(filename: String): DatabaseBackupsAdminClient.DownloadDatabaseBackupResponse {
    try {
      val response = configuration.client.`get`("admin/database-backups/{filename}".replace("/{filename}", "/${filename.encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
      }
      return when (response.status.value) {
        200 -> DatabaseBackupsAdminClient.DownloadDatabaseBackupResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> DatabaseBackupsAdminClient.DownloadDatabaseBackupResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DatabaseBackupsAdminClient.DownloadDatabaseBackupResponseUnknownFailure(500)
    }
  }
}
