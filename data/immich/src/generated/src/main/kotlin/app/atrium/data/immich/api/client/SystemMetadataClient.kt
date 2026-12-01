package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AdminOnboardingUpdateDto
import app.atrium.`data`.immich.api.model.ReverseGeocodingStateResponseDto
import app.atrium.`data`.immich.api.model.VersionCheckStateResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface SystemMetadataClient {
  /**
   * Retrieve admin onboarding
   */
  public suspend fun getAdminOnboarding(): GetAdminOnboardingResponse

  /**
   * Update admin onboarding
   */
  public suspend fun updateAdminOnboarding(request: AdminOnboardingUpdateDto): UpdateAdminOnboardingResponse

  /**
   * Retrieve reverse geocoding state
   */
  public suspend fun getReverseGeocodingState(): GetReverseGeocodingStateResponse

  /**
   * Retrieve version check state
   */
  public suspend fun getVersionCheckState(): GetVersionCheckStateResponse

  @Serializable
  public sealed class GetAdminOnboardingResponse : OperationResponse<AdminOnboardingUpdateDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAdminOnboardingResponseSuccess(
    override val body: AdminOnboardingUpdateDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAdminOnboardingResponse(),
      OperationResponseSuccess<AdminOnboardingUpdateDto>

  @Serializable
  public data class GetAdminOnboardingResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAdminOnboardingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateAdminOnboardingResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateAdminOnboardingResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAdminOnboardingResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateAdminOnboardingResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAdminOnboardingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetReverseGeocodingStateResponse : OperationResponse<ReverseGeocodingStateResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetReverseGeocodingStateResponseSuccess(
    override val body: ReverseGeocodingStateResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetReverseGeocodingStateResponse(),
      OperationResponseSuccess<ReverseGeocodingStateResponseDto>

  @Serializable
  public data class GetReverseGeocodingStateResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetReverseGeocodingStateResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetVersionCheckStateResponse : OperationResponse<VersionCheckStateResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetVersionCheckStateResponseSuccess(
    override val body: VersionCheckStateResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetVersionCheckStateResponse(),
      OperationResponseSuccess<VersionCheckStateResponseDto>

  @Serializable
  public data class GetVersionCheckStateResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetVersionCheckStateResponse(),
      OperationResponseUnknownFailure
}

public fun SystemMetadataClient(configuration: ClientConfiguration = defaultClientConfiguration): SystemMetadataClient = DefaultSystemMetadataClient(configuration)

public class DefaultSystemMetadataClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : SystemMetadataClient {
  override suspend fun getAdminOnboarding(): SystemMetadataClient.GetAdminOnboardingResponse {
    try {
      val response = configuration.client.`get`("system-metadata/admin-onboarding") {
      }
      return when (response.status.value) {
        200 -> SystemMetadataClient.GetAdminOnboardingResponseSuccess(response.body<AdminOnboardingUpdateDto>(), response.headers)
        else -> SystemMetadataClient.GetAdminOnboardingResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SystemMetadataClient.GetAdminOnboardingResponseUnknownFailure(500)
    }
  }

  override suspend fun updateAdminOnboarding(request: AdminOnboardingUpdateDto): SystemMetadataClient.UpdateAdminOnboardingResponse {
    try {
      val response = configuration.client.post("system-metadata/admin-onboarding") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> SystemMetadataClient.UpdateAdminOnboardingResponseSuccess(response.headers)
        else -> SystemMetadataClient.UpdateAdminOnboardingResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SystemMetadataClient.UpdateAdminOnboardingResponseUnknownFailure(500)
    }
  }

  override suspend fun getReverseGeocodingState(): SystemMetadataClient.GetReverseGeocodingStateResponse {
    try {
      val response = configuration.client.`get`("system-metadata/reverse-geocoding-state") {
      }
      return when (response.status.value) {
        200 -> SystemMetadataClient.GetReverseGeocodingStateResponseSuccess(response.body<ReverseGeocodingStateResponseDto>(), response.headers)
        else -> SystemMetadataClient.GetReverseGeocodingStateResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SystemMetadataClient.GetReverseGeocodingStateResponseUnknownFailure(500)
    }
  }

  override suspend fun getVersionCheckState(): SystemMetadataClient.GetVersionCheckStateResponse {
    try {
      val response = configuration.client.`get`("system-metadata/version-check-state") {
      }
      return when (response.status.value) {
        200 -> SystemMetadataClient.GetVersionCheckStateResponseSuccess(response.body<VersionCheckStateResponseDto>(), response.headers)
        else -> SystemMetadataClient.GetVersionCheckStateResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SystemMetadataClient.GetVersionCheckStateResponseUnknownFailure(500)
    }
  }
}
