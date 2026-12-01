package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.CalendarHeatmapResponseDto
import app.atrium.`data`.immich.api.model.CalendarHeatmapType
import app.atrium.`data`.immich.api.model.CreateProfileImageResponseDto
import app.atrium.`data`.immich.api.model.LicenseKeyDto
import app.atrium.`data`.immich.api.model.LicenseResponseDto
import app.atrium.`data`.immich.api.model.OnboardingDto
import app.atrium.`data`.immich.api.model.OnboardingResponseDto
import app.atrium.`data`.immich.api.model.UserAdminResponseDto
import app.atrium.`data`.immich.api.model.UserPreferencesResponseDto
import app.atrium.`data`.immich.api.model.UserPreferencesUpdateDto
import app.atrium.`data`.immich.api.model.UserResponseDto
import app.atrium.`data`.immich.api.model.UserUpdateMeDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.delete
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.put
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
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface UsersClient {
  /**
   * Get all users
   */
  public suspend fun searchUsers(): SearchUsersResponse

  /**
   * Get current user
   */
  public suspend fun getMyUser(): GetMyUserResponse

  /**
   * Update current user
   */
  public suspend fun updateMyUser(request: UserUpdateMeDto): UpdateMyUserResponse

  /**
   * Retrieve calendar heatmap activity
   */
  public suspend fun getMyCalendarHeatmap(
    from: String? = null,
    to: String? = null,
    type: CalendarHeatmapType? = null,
  ): GetMyCalendarHeatmapResponse

  /**
   * Retrieve user product key
   */
  public suspend fun getUserLicense(): GetUserLicenseResponse

  /**
   * Set user product key
   */
  public suspend fun setUserLicense(request: LicenseKeyDto): SetUserLicenseResponse

  /**
   * Delete user product key
   */
  public suspend fun deleteUserLicense(): DeleteUserLicenseResponse

  /**
   * Retrieve user onboarding
   */
  public suspend fun getUserOnboarding(): GetUserOnboardingResponse

  /**
   * Update user onboarding
   */
  public suspend fun setUserOnboarding(request: OnboardingDto): SetUserOnboardingResponse

  /**
   * Delete user onboarding
   */
  public suspend fun deleteUserOnboarding(): DeleteUserOnboardingResponse

  /**
   * Get my preferences
   */
  public suspend fun getMyPreferences(): GetMyPreferencesResponse

  /**
   * Update my preferences
   */
  public suspend fun updateMyPreferences(request: UserPreferencesUpdateDto): UpdateMyPreferencesResponse

  /**
   * Create user profile image
   */
  public suspend fun createProfileImage(form: CreateProfileImageForm): CreateProfileImageResponse

  /**
   * Delete user profile image
   */
  public suspend fun deleteProfileImage(): DeleteProfileImageResponse

  /**
   * Retrieve a user
   */
  public suspend fun getUser(id: String): GetUserResponse

  /**
   * Retrieve user profile image
   */
  public suspend fun getProfileImage(id: String): GetProfileImageResponse

  @Serializable
  public sealed class SearchUsersResponse : OperationResponse<List<UserResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchUsersResponseSuccess(
    override val body: List<UserResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchUsersResponse(),
      OperationResponseSuccess<List<UserResponseDto>>

  @Serializable
  public data class SearchUsersResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchUsersResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMyUserResponse : OperationResponse<UserAdminResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMyUserResponseSuccess(
    override val body: UserAdminResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMyUserResponse(),
      OperationResponseSuccess<UserAdminResponseDto>

  @Serializable
  public data class GetMyUserResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMyUserResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateMyUserResponse : OperationResponse<UserAdminResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateMyUserResponseSuccess(
    override val body: UserAdminResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateMyUserResponse(),
      OperationResponseSuccess<UserAdminResponseDto>

  @Serializable
  public data class UpdateMyUserResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateMyUserResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMyCalendarHeatmapResponse : OperationResponse<CalendarHeatmapResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMyCalendarHeatmapResponseSuccess(
    override val body: CalendarHeatmapResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMyCalendarHeatmapResponse(),
      OperationResponseSuccess<CalendarHeatmapResponseDto>

  @Serializable
  public data class GetMyCalendarHeatmapResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMyCalendarHeatmapResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUserLicenseResponse : OperationResponse<LicenseResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUserLicenseResponseSuccess(
    override val body: LicenseResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserLicenseResponse(),
      OperationResponseSuccess<LicenseResponseDto>

  @Serializable
  public data class GetUserLicenseResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserLicenseResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetUserLicenseResponse : OperationResponse<LicenseResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetUserLicenseResponseSuccess(
    override val body: LicenseResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetUserLicenseResponse(),
      OperationResponseSuccess<LicenseResponseDto>

  @Serializable
  public data class SetUserLicenseResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetUserLicenseResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteUserLicenseResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteUserLicenseResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteUserLicenseResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteUserLicenseResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteUserLicenseResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUserOnboardingResponse : OperationResponse<OnboardingResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUserOnboardingResponseSuccess(
    override val body: OnboardingResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserOnboardingResponse(),
      OperationResponseSuccess<OnboardingResponseDto>

  @Serializable
  public data class GetUserOnboardingResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserOnboardingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetUserOnboardingResponse : OperationResponse<OnboardingResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetUserOnboardingResponseSuccess(
    override val body: OnboardingResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetUserOnboardingResponse(),
      OperationResponseSuccess<OnboardingResponseDto>

  @Serializable
  public data class SetUserOnboardingResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetUserOnboardingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteUserOnboardingResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteUserOnboardingResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteUserOnboardingResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteUserOnboardingResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteUserOnboardingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMyPreferencesResponse : OperationResponse<UserPreferencesResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMyPreferencesResponseSuccess(
    override val body: UserPreferencesResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMyPreferencesResponse(),
      OperationResponseSuccess<UserPreferencesResponseDto>

  @Serializable
  public data class GetMyPreferencesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMyPreferencesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateMyPreferencesResponse : OperationResponse<UserPreferencesResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateMyPreferencesResponseSuccess(
    override val body: UserPreferencesResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateMyPreferencesResponse(),
      OperationResponseSuccess<UserPreferencesResponseDto>

  @Serializable
  public data class UpdateMyPreferencesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateMyPreferencesResponse(),
      OperationResponseUnknownFailure

  public data class CreateProfileImageForm(
    public val `file`: CreateProfileImageFormFile,
  )

  public data class CreateProfileImageFormFile(
    public val bytes: ByteArray,
    public val contentType: ContentType,
    public val filename: String = "upload",
  )

  @Serializable
  public sealed class CreateProfileImageResponse : OperationResponse<CreateProfileImageResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateProfileImageResponseSuccess(
    override val body: CreateProfileImageResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateProfileImageResponse(),
      OperationResponseSuccess<CreateProfileImageResponseDto>

  @Serializable
  public data class CreateProfileImageResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateProfileImageResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteProfileImageResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteProfileImageResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteProfileImageResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteProfileImageResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteProfileImageResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUserResponse : OperationResponse<UserResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUserResponseSuccess(
    override val body: UserResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserResponse(),
      OperationResponseSuccess<UserResponseDto>

  @Serializable
  public data class GetUserResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetProfileImageResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetProfileImageResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetProfileImageResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class GetProfileImageResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetProfileImageResponse(),
      OperationResponseUnknownFailure
}

public fun UsersClient(configuration: ClientConfiguration = defaultClientConfiguration): UsersClient = DefaultUsersClient(configuration)

public class DefaultUsersClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : UsersClient {
  override suspend fun searchUsers(): UsersClient.SearchUsersResponse {
    try {
      val response = configuration.client.`get`("users") {
      }
      return when (response.status.value) {
        200 -> UsersClient.SearchUsersResponseSuccess(response.body<List<UserResponseDto>>(), response.headers)
        else -> UsersClient.SearchUsersResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.SearchUsersResponseUnknownFailure(500)
    }
  }

  override suspend fun getMyUser(): UsersClient.GetMyUserResponse {
    try {
      val response = configuration.client.`get`("users/me") {
      }
      return when (response.status.value) {
        200 -> UsersClient.GetMyUserResponseSuccess(response.body<UserAdminResponseDto>(), response.headers)
        else -> UsersClient.GetMyUserResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.GetMyUserResponseUnknownFailure(500)
    }
  }

  override suspend fun updateMyUser(request: UserUpdateMeDto): UsersClient.UpdateMyUserResponse {
    try {
      val response = configuration.client.put("users/me") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> UsersClient.UpdateMyUserResponseSuccess(response.body<UserAdminResponseDto>(), response.headers)
        else -> UsersClient.UpdateMyUserResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.UpdateMyUserResponseUnknownFailure(500)
    }
  }

  override suspend fun getMyCalendarHeatmap(
    from: String?,
    to: String?,
    type: CalendarHeatmapType?,
  ): UsersClient.GetMyCalendarHeatmapResponse {
    try {
      val response = configuration.client.`get`("users/me/calendar-heatmap") {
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
        200 -> UsersClient.GetMyCalendarHeatmapResponseSuccess(response.body<CalendarHeatmapResponseDto>(), response.headers)
        else -> UsersClient.GetMyCalendarHeatmapResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.GetMyCalendarHeatmapResponseUnknownFailure(500)
    }
  }

  override suspend fun getUserLicense(): UsersClient.GetUserLicenseResponse {
    try {
      val response = configuration.client.`get`("users/me/license") {
      }
      return when (response.status.value) {
        200 -> UsersClient.GetUserLicenseResponseSuccess(response.body<LicenseResponseDto>(), response.headers)
        else -> UsersClient.GetUserLicenseResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.GetUserLicenseResponseUnknownFailure(500)
    }
  }

  override suspend fun setUserLicense(request: LicenseKeyDto): UsersClient.SetUserLicenseResponse {
    try {
      val response = configuration.client.put("users/me/license") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> UsersClient.SetUserLicenseResponseSuccess(response.body<LicenseResponseDto>(), response.headers)
        else -> UsersClient.SetUserLicenseResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.SetUserLicenseResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteUserLicense(): UsersClient.DeleteUserLicenseResponse {
    try {
      val response = configuration.client.delete("users/me/license") {
      }
      return when (response.status.value) {
        204 -> UsersClient.DeleteUserLicenseResponseSuccess(response.headers)
        else -> UsersClient.DeleteUserLicenseResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.DeleteUserLicenseResponseUnknownFailure(500)
    }
  }

  override suspend fun getUserOnboarding(): UsersClient.GetUserOnboardingResponse {
    try {
      val response = configuration.client.`get`("users/me/onboarding") {
      }
      return when (response.status.value) {
        200 -> UsersClient.GetUserOnboardingResponseSuccess(response.body<OnboardingResponseDto>(), response.headers)
        else -> UsersClient.GetUserOnboardingResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.GetUserOnboardingResponseUnknownFailure(500)
    }
  }

  override suspend fun setUserOnboarding(request: OnboardingDto): UsersClient.SetUserOnboardingResponse {
    try {
      val response = configuration.client.put("users/me/onboarding") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> UsersClient.SetUserOnboardingResponseSuccess(response.body<OnboardingResponseDto>(), response.headers)
        else -> UsersClient.SetUserOnboardingResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.SetUserOnboardingResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteUserOnboarding(): UsersClient.DeleteUserOnboardingResponse {
    try {
      val response = configuration.client.delete("users/me/onboarding") {
      }
      return when (response.status.value) {
        204 -> UsersClient.DeleteUserOnboardingResponseSuccess(response.headers)
        else -> UsersClient.DeleteUserOnboardingResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.DeleteUserOnboardingResponseUnknownFailure(500)
    }
  }

  override suspend fun getMyPreferences(): UsersClient.GetMyPreferencesResponse {
    try {
      val response = configuration.client.`get`("users/me/preferences") {
      }
      return when (response.status.value) {
        200 -> UsersClient.GetMyPreferencesResponseSuccess(response.body<UserPreferencesResponseDto>(), response.headers)
        else -> UsersClient.GetMyPreferencesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.GetMyPreferencesResponseUnknownFailure(500)
    }
  }

  override suspend fun updateMyPreferences(request: UserPreferencesUpdateDto): UsersClient.UpdateMyPreferencesResponse {
    try {
      val response = configuration.client.put("users/me/preferences") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> UsersClient.UpdateMyPreferencesResponseSuccess(response.body<UserPreferencesResponseDto>(), response.headers)
        else -> UsersClient.UpdateMyPreferencesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.UpdateMyPreferencesResponseUnknownFailure(500)
    }
  }

  override suspend fun createProfileImage(form: UsersClient.CreateProfileImageForm): UsersClient.CreateProfileImageResponse {
    try {
      val response = configuration.client.post("users/profile-image") {
        setBody(MultiPartFormDataContent(formData {
        append("file", form.file.bytes, Headers.build {
          append(HttpHeaders.ContentType, form.file.contentType.toString())
          append(HttpHeaders.ContentDisposition, "form-data; name=\"file\"; filename=\"" + form.file.filename + "\"")
        })
        }))
      }
      return when (response.status.value) {
        201 -> UsersClient.CreateProfileImageResponseSuccess(response.body<CreateProfileImageResponseDto>(), response.headers)
        else -> UsersClient.CreateProfileImageResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.CreateProfileImageResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteProfileImage(): UsersClient.DeleteProfileImageResponse {
    try {
      val response = configuration.client.delete("users/profile-image") {
      }
      return when (response.status.value) {
        204 -> UsersClient.DeleteProfileImageResponseSuccess(response.headers)
        else -> UsersClient.DeleteProfileImageResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.DeleteProfileImageResponseUnknownFailure(500)
    }
  }

  override suspend fun getUser(id: String): UsersClient.GetUserResponse {
    try {
      val response = configuration.client.`get`("users/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> UsersClient.GetUserResponseSuccess(response.body<UserResponseDto>(), response.headers)
        else -> UsersClient.GetUserResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.GetUserResponseUnknownFailure(500)
    }
  }

  override suspend fun getProfileImage(id: String): UsersClient.GetProfileImageResponse {
    try {
      val response = configuration.client.`get`("users/{id}/profile-image".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
      }
      return when (response.status.value) {
        200 -> UsersClient.GetProfileImageResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> UsersClient.GetProfileImageResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UsersClient.GetProfileImageResponseUnknownFailure(500)
    }
  }
}
