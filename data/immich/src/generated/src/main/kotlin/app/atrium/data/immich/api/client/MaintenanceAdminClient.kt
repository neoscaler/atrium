package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.IntegrityReport
import app.atrium.`data`.immich.api.model.IntegrityReportResponseDto
import app.atrium.`data`.immich.api.model.IntegrityReportSummaryResponseDto
import app.atrium.`data`.immich.api.model.MaintenanceAuthDto
import app.atrium.`data`.immich.api.model.MaintenanceDetectInstallResponseDto
import app.atrium.`data`.immich.api.model.MaintenanceLoginDto
import app.atrium.`data`.immich.api.model.MaintenanceStatusResponseDto
import app.atrium.`data`.immich.api.model.SetMaintenanceModeDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.ByteArray
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface MaintenanceAdminClient {
  /**
   * Get integrity report by type
   */
  public suspend fun getIntegrityReport(
    cursor: String? = null,
    limit: Long? = 500,
    type: IntegrityReport,
  ): GetIntegrityReportResponse

  /**
   * Delete integrity report item
   */
  public suspend fun deleteIntegrityReport(id: String): DeleteIntegrityReportResponse

  /**
   * Download flagged file
   */
  public suspend fun getIntegrityReportFile(id: String): GetIntegrityReportFileResponse

  /**
   * Export integrity report by type as CSV
   */
  public suspend fun getIntegrityReportCsv(type: IntegrityReport): GetIntegrityReportCsvResponse

  /**
   * Get integrity report summary
   */
  public suspend fun getIntegrityReportSummary(): GetIntegrityReportSummaryResponse

  /**
   * Set maintenance mode
   */
  public suspend fun setMaintenanceMode(request: SetMaintenanceModeDto): SetMaintenanceModeResponse

  /**
   * Detect existing install
   */
  public suspend fun detectPriorInstall(): DetectPriorInstallResponse

  /**
   * Log into maintenance mode
   */
  public suspend fun maintenanceLogin(request: MaintenanceLoginDto): MaintenanceLoginResponse

  /**
   * Get maintenance mode status
   */
  public suspend fun getMaintenanceStatus(): GetMaintenanceStatusResponse

  @Serializable
  public sealed class GetIntegrityReportResponse : OperationResponse<IntegrityReportResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetIntegrityReportResponseSuccess(
    override val body: IntegrityReportResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetIntegrityReportResponse(),
      OperationResponseSuccess<IntegrityReportResponseDto>

  @Serializable
  public data class GetIntegrityReportResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetIntegrityReportResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteIntegrityReportResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteIntegrityReportResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteIntegrityReportResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteIntegrityReportResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteIntegrityReportResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetIntegrityReportFileResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetIntegrityReportFileResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetIntegrityReportFileResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class GetIntegrityReportFileResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetIntegrityReportFileResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetIntegrityReportCsvResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetIntegrityReportCsvResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetIntegrityReportCsvResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class GetIntegrityReportCsvResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetIntegrityReportCsvResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetIntegrityReportSummaryResponse : OperationResponse<IntegrityReportSummaryResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetIntegrityReportSummaryResponseSuccess(
    override val body: IntegrityReportSummaryResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetIntegrityReportSummaryResponse(),
      OperationResponseSuccess<IntegrityReportSummaryResponseDto>

  @Serializable
  public data class GetIntegrityReportSummaryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetIntegrityReportSummaryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetMaintenanceModeResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetMaintenanceModeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetMaintenanceModeResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetMaintenanceModeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetMaintenanceModeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DetectPriorInstallResponse : OperationResponse<MaintenanceDetectInstallResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DetectPriorInstallResponseSuccess(
    override val body: MaintenanceDetectInstallResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DetectPriorInstallResponse(),
      OperationResponseSuccess<MaintenanceDetectInstallResponseDto>

  @Serializable
  public data class DetectPriorInstallResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DetectPriorInstallResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class MaintenanceLoginResponse : OperationResponse<MaintenanceAuthDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class MaintenanceLoginResponseSuccess(
    override val body: MaintenanceAuthDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MaintenanceLoginResponse(),
      OperationResponseSuccess<MaintenanceAuthDto>

  @Serializable
  public data class MaintenanceLoginResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MaintenanceLoginResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMaintenanceStatusResponse : OperationResponse<MaintenanceStatusResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMaintenanceStatusResponseSuccess(
    override val body: MaintenanceStatusResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMaintenanceStatusResponse(),
      OperationResponseSuccess<MaintenanceStatusResponseDto>

  @Serializable
  public data class GetMaintenanceStatusResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMaintenanceStatusResponse(),
      OperationResponseUnknownFailure
}

public fun MaintenanceAdminClient(configuration: ClientConfiguration = defaultClientConfiguration): MaintenanceAdminClient = DefaultMaintenanceAdminClient(configuration)

public class DefaultMaintenanceAdminClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : MaintenanceAdminClient {
  override suspend fun getIntegrityReport(
    cursor: String?,
    limit: Long?,
    type: IntegrityReport,
  ): MaintenanceAdminClient.GetIntegrityReportResponse {
    try {
      val response = configuration.client.`get`("admin/integrity/report") {
        url {
          if (cursor != null) {
            parameters.append("cursor", cursor)
          }
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          parameters.append("type", type.serialName())
        }
      }
      return when (response.status.value) {
        200 -> MaintenanceAdminClient.GetIntegrityReportResponseSuccess(response.body<IntegrityReportResponseDto>(), response.headers)
        else -> MaintenanceAdminClient.GetIntegrityReportResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MaintenanceAdminClient.GetIntegrityReportResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteIntegrityReport(id: String): MaintenanceAdminClient.DeleteIntegrityReportResponse {
    try {
      val response = configuration.client.delete("admin/integrity/report/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> MaintenanceAdminClient.DeleteIntegrityReportResponseSuccess(response.headers)
        else -> MaintenanceAdminClient.DeleteIntegrityReportResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MaintenanceAdminClient.DeleteIntegrityReportResponseUnknownFailure(500)
    }
  }

  override suspend fun getIntegrityReportFile(id: String): MaintenanceAdminClient.GetIntegrityReportFileResponse {
    try {
      val response = configuration.client.`get`("admin/integrity/report/{id}/file".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
      }
      return when (response.status.value) {
        200 -> MaintenanceAdminClient.GetIntegrityReportFileResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> MaintenanceAdminClient.GetIntegrityReportFileResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MaintenanceAdminClient.GetIntegrityReportFileResponseUnknownFailure(500)
    }
  }

  override suspend fun getIntegrityReportCsv(type: IntegrityReport): MaintenanceAdminClient.GetIntegrityReportCsvResponse {
    try {
      val response = configuration.client.`get`("admin/integrity/report/{type}/csv".replace("/{type}", "/${type.serialName().encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
      }
      return when (response.status.value) {
        200 -> MaintenanceAdminClient.GetIntegrityReportCsvResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> MaintenanceAdminClient.GetIntegrityReportCsvResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MaintenanceAdminClient.GetIntegrityReportCsvResponseUnknownFailure(500)
    }
  }

  override suspend fun getIntegrityReportSummary(): MaintenanceAdminClient.GetIntegrityReportSummaryResponse {
    try {
      val response = configuration.client.`get`("admin/integrity/summary") {
      }
      return when (response.status.value) {
        200 -> MaintenanceAdminClient.GetIntegrityReportSummaryResponseSuccess(response.body<IntegrityReportSummaryResponseDto>(), response.headers)
        else -> MaintenanceAdminClient.GetIntegrityReportSummaryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MaintenanceAdminClient.GetIntegrityReportSummaryResponseUnknownFailure(500)
    }
  }

  override suspend fun setMaintenanceMode(request: SetMaintenanceModeDto): MaintenanceAdminClient.SetMaintenanceModeResponse {
    try {
      val response = configuration.client.post("admin/maintenance") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> MaintenanceAdminClient.SetMaintenanceModeResponseSuccess(response.headers)
        else -> MaintenanceAdminClient.SetMaintenanceModeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MaintenanceAdminClient.SetMaintenanceModeResponseUnknownFailure(500)
    }
  }

  override suspend fun detectPriorInstall(): MaintenanceAdminClient.DetectPriorInstallResponse {
    try {
      val response = configuration.client.`get`("admin/maintenance/detect-install") {
      }
      return when (response.status.value) {
        200 -> MaintenanceAdminClient.DetectPriorInstallResponseSuccess(response.body<MaintenanceDetectInstallResponseDto>(), response.headers)
        else -> MaintenanceAdminClient.DetectPriorInstallResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MaintenanceAdminClient.DetectPriorInstallResponseUnknownFailure(500)
    }
  }

  override suspend fun maintenanceLogin(request: MaintenanceLoginDto): MaintenanceAdminClient.MaintenanceLoginResponse {
    try {
      val response = configuration.client.post("admin/maintenance/login") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> MaintenanceAdminClient.MaintenanceLoginResponseSuccess(response.body<MaintenanceAuthDto>(), response.headers)
        else -> MaintenanceAdminClient.MaintenanceLoginResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MaintenanceAdminClient.MaintenanceLoginResponseUnknownFailure(500)
    }
  }

  override suspend fun getMaintenanceStatus(): MaintenanceAdminClient.GetMaintenanceStatusResponse {
    try {
      val response = configuration.client.`get`("admin/maintenance/status") {
      }
      return when (response.status.value) {
        200 -> MaintenanceAdminClient.GetMaintenanceStatusResponseSuccess(response.body<MaintenanceStatusResponseDto>(), response.headers)
        else -> MaintenanceAdminClient.GetMaintenanceStatusResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MaintenanceAdminClient.GetMaintenanceStatusResponseUnknownFailure(500)
    }
  }
}
