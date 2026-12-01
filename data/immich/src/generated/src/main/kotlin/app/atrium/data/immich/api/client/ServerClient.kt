package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.LicenseKeyDto
import app.atrium.`data`.immich.api.model.LicenseResponseDto
import app.atrium.`data`.immich.api.model.ServerAboutResponseDto
import app.atrium.`data`.immich.api.model.ServerApkLinksDto
import app.atrium.`data`.immich.api.model.ServerConfigDto
import app.atrium.`data`.immich.api.model.ServerFeaturesDto
import app.atrium.`data`.immich.api.model.ServerMediaTypesResponseDto
import app.atrium.`data`.immich.api.model.ServerPingResponse
import app.atrium.`data`.immich.api.model.ServerStatsResponseDto
import app.atrium.`data`.immich.api.model.ServerStorageResponseDto
import app.atrium.`data`.immich.api.model.ServerVersionHistoryResponseDto
import app.atrium.`data`.immich.api.model.ServerVersionResponseDto
import app.atrium.`data`.immich.api.model.VersionCheckStateResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface ServerClient {
  /**
   * Get server information
   */
  public suspend fun getAboutInfo(): GetAboutInfoResponse

  /**
   * Get APK links
   */
  public suspend fun getApkLinks(): GetApkLinksResponse

  /**
   * Get config
   */
  public suspend fun getServerConfig(): GetServerConfigResponse

  /**
   * Get features
   */
  public suspend fun getServerFeatures(): GetServerFeaturesResponse

  /**
   * Get product key
   */
  public suspend fun getServerLicense(): GetServerLicenseResponse

  /**
   * Set server product key
   */
  public suspend fun setServerLicense(request: LicenseKeyDto): SetServerLicenseResponse

  /**
   * Delete server product key
   */
  public suspend fun deleteServerLicense(): DeleteServerLicenseResponse

  /**
   * Get supported media types
   */
  public suspend fun getSupportedMediaTypes(): GetSupportedMediaTypesResponse

  /**
   * Ping
   */
  public suspend fun pingServer(): PingServerResponse

  /**
   * Get statistics
   */
  public suspend fun getServerStatistics(): GetServerStatisticsResponse

  /**
   * Get storage
   */
  public suspend fun getStorage(): GetStorageResponse

  /**
   * Get server version
   */
  public suspend fun getServerVersion(): GetServerVersionResponse

  /**
   * Get version check status
   */
  public suspend fun getVersionCheck(): GetVersionCheckResponse

  /**
   * Get version history
   */
  public suspend fun getVersionHistory(): GetVersionHistoryResponse

  @Serializable
  public sealed class GetAboutInfoResponse : OperationResponse<ServerAboutResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAboutInfoResponseSuccess(
    override val body: ServerAboutResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAboutInfoResponse(),
      OperationResponseSuccess<ServerAboutResponseDto>

  @Serializable
  public data class GetAboutInfoResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAboutInfoResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetApkLinksResponse : OperationResponse<ServerApkLinksDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetApkLinksResponseSuccess(
    override val body: ServerApkLinksDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetApkLinksResponse(),
      OperationResponseSuccess<ServerApkLinksDto>

  @Serializable
  public data class GetApkLinksResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetApkLinksResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetServerConfigResponse : OperationResponse<ServerConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetServerConfigResponseSuccess(
    override val body: ServerConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerConfigResponse(),
      OperationResponseSuccess<ServerConfigDto>

  @Serializable
  public data class GetServerConfigResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerConfigResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetServerFeaturesResponse : OperationResponse<ServerFeaturesDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetServerFeaturesResponseSuccess(
    override val body: ServerFeaturesDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerFeaturesResponse(),
      OperationResponseSuccess<ServerFeaturesDto>

  @Serializable
  public data class GetServerFeaturesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerFeaturesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetServerLicenseResponse : OperationResponse<LicenseResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetServerLicenseResponseSuccess(
    override val body: LicenseResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerLicenseResponse(),
      OperationResponseSuccess<LicenseResponseDto>

  @Serializable
  public data class GetServerLicenseResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerLicenseResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetServerLicenseResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerLicenseResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetServerLicenseResponse : OperationResponse<LicenseResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetServerLicenseResponseSuccess(
    override val body: LicenseResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetServerLicenseResponse(),
      OperationResponseSuccess<LicenseResponseDto>

  @Serializable
  public data class SetServerLicenseResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetServerLicenseResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteServerLicenseResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteServerLicenseResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteServerLicenseResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteServerLicenseResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteServerLicenseResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetSupportedMediaTypesResponse : OperationResponse<ServerMediaTypesResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSupportedMediaTypesResponseSuccess(
    override val body: ServerMediaTypesResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSupportedMediaTypesResponse(),
      OperationResponseSuccess<ServerMediaTypesResponseDto>

  @Serializable
  public data class GetSupportedMediaTypesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSupportedMediaTypesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class PingServerResponse : OperationResponse<ServerPingResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PingServerResponseSuccess(
    override val body: ServerPingResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PingServerResponse(),
      OperationResponseSuccess<ServerPingResponse>

  @Serializable
  public data class PingServerResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PingServerResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetServerStatisticsResponse : OperationResponse<ServerStatsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetServerStatisticsResponseSuccess(
    override val body: ServerStatsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerStatisticsResponse(),
      OperationResponseSuccess<ServerStatsResponseDto>

  @Serializable
  public data class GetServerStatisticsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerStatisticsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetStorageResponse : OperationResponse<ServerStorageResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetStorageResponseSuccess(
    override val body: ServerStorageResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStorageResponse(),
      OperationResponseSuccess<ServerStorageResponseDto>

  @Serializable
  public data class GetStorageResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStorageResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetServerVersionResponse : OperationResponse<ServerVersionResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetServerVersionResponseSuccess(
    override val body: ServerVersionResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerVersionResponse(),
      OperationResponseSuccess<ServerVersionResponseDto>

  @Serializable
  public data class GetServerVersionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerVersionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetVersionCheckResponse : OperationResponse<VersionCheckStateResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetVersionCheckResponseSuccess(
    override val body: VersionCheckStateResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetVersionCheckResponse(),
      OperationResponseSuccess<VersionCheckStateResponseDto>

  @Serializable
  public data class GetVersionCheckResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetVersionCheckResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetVersionHistoryResponse : OperationResponse<List<ServerVersionHistoryResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetVersionHistoryResponseSuccess(
    override val body: List<ServerVersionHistoryResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetVersionHistoryResponse(),
      OperationResponseSuccess<List<ServerVersionHistoryResponseDto>>

  @Serializable
  public data class GetVersionHistoryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetVersionHistoryResponse(),
      OperationResponseUnknownFailure
}

public fun ServerClient(configuration: ClientConfiguration = defaultClientConfiguration): ServerClient = DefaultServerClient(configuration)

public class DefaultServerClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ServerClient {
  override suspend fun getAboutInfo(): ServerClient.GetAboutInfoResponse {
    try {
      val response = configuration.client.`get`("server/about") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetAboutInfoResponseSuccess(response.body<ServerAboutResponseDto>(), response.headers)
        else -> ServerClient.GetAboutInfoResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetAboutInfoResponseUnknownFailure(500)
    }
  }

  override suspend fun getApkLinks(): ServerClient.GetApkLinksResponse {
    try {
      val response = configuration.client.`get`("server/apk-links") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetApkLinksResponseSuccess(response.body<ServerApkLinksDto>(), response.headers)
        else -> ServerClient.GetApkLinksResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetApkLinksResponseUnknownFailure(500)
    }
  }

  override suspend fun getServerConfig(): ServerClient.GetServerConfigResponse {
    try {
      val response = configuration.client.`get`("server/config") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetServerConfigResponseSuccess(response.body<ServerConfigDto>(), response.headers)
        else -> ServerClient.GetServerConfigResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetServerConfigResponseUnknownFailure(500)
    }
  }

  override suspend fun getServerFeatures(): ServerClient.GetServerFeaturesResponse {
    try {
      val response = configuration.client.`get`("server/features") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetServerFeaturesResponseSuccess(response.body<ServerFeaturesDto>(), response.headers)
        else -> ServerClient.GetServerFeaturesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetServerFeaturesResponseUnknownFailure(500)
    }
  }

  override suspend fun getServerLicense(): ServerClient.GetServerLicenseResponse {
    try {
      val response = configuration.client.`get`("server/license") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetServerLicenseResponseSuccess(response.body<LicenseResponseDto>(), response.headers)
        404 -> ServerClient.GetServerLicenseResponseFailure(response.headers)
        else -> ServerClient.GetServerLicenseResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetServerLicenseResponseUnknownFailure(500)
    }
  }

  override suspend fun setServerLicense(request: LicenseKeyDto): ServerClient.SetServerLicenseResponse {
    try {
      val response = configuration.client.put("server/license") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ServerClient.SetServerLicenseResponseSuccess(response.body<LicenseResponseDto>(), response.headers)
        else -> ServerClient.SetServerLicenseResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.SetServerLicenseResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteServerLicense(): ServerClient.DeleteServerLicenseResponse {
    try {
      val response = configuration.client.delete("server/license") {
      }
      return when (response.status.value) {
        204 -> ServerClient.DeleteServerLicenseResponseSuccess(response.headers)
        else -> ServerClient.DeleteServerLicenseResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.DeleteServerLicenseResponseUnknownFailure(500)
    }
  }

  override suspend fun getSupportedMediaTypes(): ServerClient.GetSupportedMediaTypesResponse {
    try {
      val response = configuration.client.`get`("server/media-types") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetSupportedMediaTypesResponseSuccess(response.body<ServerMediaTypesResponseDto>(), response.headers)
        else -> ServerClient.GetSupportedMediaTypesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetSupportedMediaTypesResponseUnknownFailure(500)
    }
  }

  override suspend fun pingServer(): ServerClient.PingServerResponse {
    try {
      val response = configuration.client.`get`("server/ping") {
      }
      return when (response.status.value) {
        200 -> ServerClient.PingServerResponseSuccess(response.body<ServerPingResponse>(), response.headers)
        else -> ServerClient.PingServerResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.PingServerResponseUnknownFailure(500)
    }
  }

  override suspend fun getServerStatistics(): ServerClient.GetServerStatisticsResponse {
    try {
      val response = configuration.client.`get`("server/statistics") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetServerStatisticsResponseSuccess(response.body<ServerStatsResponseDto>(), response.headers)
        else -> ServerClient.GetServerStatisticsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetServerStatisticsResponseUnknownFailure(500)
    }
  }

  override suspend fun getStorage(): ServerClient.GetStorageResponse {
    try {
      val response = configuration.client.`get`("server/storage") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetStorageResponseSuccess(response.body<ServerStorageResponseDto>(), response.headers)
        else -> ServerClient.GetStorageResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetStorageResponseUnknownFailure(500)
    }
  }

  override suspend fun getServerVersion(): ServerClient.GetServerVersionResponse {
    try {
      val response = configuration.client.`get`("server/version") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetServerVersionResponseSuccess(response.body<ServerVersionResponseDto>(), response.headers)
        else -> ServerClient.GetServerVersionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetServerVersionResponseUnknownFailure(500)
    }
  }

  override suspend fun getVersionCheck(): ServerClient.GetVersionCheckResponse {
    try {
      val response = configuration.client.`get`("server/version-check") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetVersionCheckResponseSuccess(response.body<VersionCheckStateResponseDto>(), response.headers)
        else -> ServerClient.GetVersionCheckResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetVersionCheckResponseUnknownFailure(500)
    }
  }

  override suspend fun getVersionHistory(): ServerClient.GetVersionHistoryResponse {
    try {
      val response = configuration.client.`get`("server/version-history") {
      }
      return when (response.status.value) {
        200 -> ServerClient.GetVersionHistoryResponseSuccess(response.body<List<ServerVersionHistoryResponseDto>>(), response.headers)
        else -> ServerClient.GetVersionHistoryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ServerClient.GetVersionHistoryResponseUnknownFailure(500)
    }
  }
}
