package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AuthCodeCreateDto
import app.atrium.`data`.immich.api.model.AuthCodeExchangeDto
import app.atrium.`data`.immich.api.model.AuthCodeResponseDto
import app.atrium.`data`.immich.api.model.AuthStatusResponseDto
import app.atrium.`data`.immich.api.model.ChangePasswordDto
import app.atrium.`data`.immich.api.model.LoginCredentialDto
import app.atrium.`data`.immich.api.model.LoginResponseDto
import app.atrium.`data`.immich.api.model.LogoutResponseDto
import app.atrium.`data`.immich.api.model.OAuthAuthorizeResponseDto
import app.atrium.`data`.immich.api.model.OAuthCallbackDto
import app.atrium.`data`.immich.api.model.OAuthConfigDto
import app.atrium.`data`.immich.api.model.PinCodeChangeDto
import app.atrium.`data`.immich.api.model.PinCodeResetDto
import app.atrium.`data`.immich.api.model.PinCodeSetupDto
import app.atrium.`data`.immich.api.model.SessionUnlockDto
import app.atrium.`data`.immich.api.model.SignUpDto
import app.atrium.`data`.immich.api.model.UserAdminResponseDto
import app.atrium.`data`.immich.api.model.ValidateAccessTokenResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.Parameters
import io.ktor.http.contentType
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface AuthenticationClient {
  /**
   * Register admin
   */
  public suspend fun signUpAdmin(request: SignUpDto): SignUpAdminResponse

  /**
   * Change password
   */
  public suspend fun changePassword(request: ChangePasswordDto): ChangePasswordResponse

  /**
   * Create app login code
   */
  public suspend fun createAuthCode(request: AuthCodeCreateDto): CreateAuthCodeResponse

  /**
   * Exchange app login code
   */
  public suspend fun exchangeAuthCode(request: AuthCodeExchangeDto): ExchangeAuthCodeResponse

  /**
   * Login
   */
  public suspend fun login(request: LoginCredentialDto): LoginResponse

  /**
   * Logout
   */
  public suspend fun logout(): LogoutResponse

  /**
   * Change pin code
   */
  public suspend fun changePinCode(request: PinCodeChangeDto): ChangePinCodeResponse

  /**
   * Setup pin code
   */
  public suspend fun setupPinCode(request: PinCodeSetupDto): SetupPinCodeResponse

  /**
   * Reset pin code
   */
  public suspend fun resetPinCode(request: PinCodeResetDto): ResetPinCodeResponse

  /**
   * Lock auth session
   */
  public suspend fun lockAuthSession(): LockAuthSessionResponse

  /**
   * Unlock auth session
   */
  public suspend fun unlockAuthSession(request: SessionUnlockDto): UnlockAuthSessionResponse

  /**
   * Retrieve auth status
   */
  public suspend fun getAuthStatus(): GetAuthStatusResponse

  /**
   * Validate access token
   */
  public suspend fun validateAccessToken(): ValidateAccessTokenResponse

  /**
   * Start OAuth
   */
  public suspend fun startOAuth(request: OAuthConfigDto): StartOAuthResponse

  /**
   * Backchannel OAuth logout
   */
  public suspend fun logoutOAuth(form: LogoutOAuthForm): LogoutOAuthResponse

  /**
   * Finish OAuth
   */
  public suspend fun finishOAuth(request: OAuthCallbackDto): FinishOAuthResponse

  /**
   * Link OAuth account
   */
  public suspend fun linkOAuthAccount(request: OAuthCallbackDto): LinkOAuthAccountResponse

  /**
   * Redirect OAuth to mobile
   */
  public suspend fun redirectOAuthToMobile(): RedirectOAuthToMobileResponse

  /**
   * Unlink OAuth account
   */
  public suspend fun unlinkOAuthAccount(): UnlinkOAuthAccountResponse

  @Serializable
  public sealed class SignUpAdminResponse : OperationResponse<UserAdminResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SignUpAdminResponseSuccess(
    override val body: UserAdminResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SignUpAdminResponse(),
      OperationResponseSuccess<UserAdminResponseDto>

  @Serializable
  public data class SignUpAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SignUpAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ChangePasswordResponse : OperationResponse<UserAdminResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ChangePasswordResponseSuccess(
    override val body: UserAdminResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ChangePasswordResponse(),
      OperationResponseSuccess<UserAdminResponseDto>

  @Serializable
  public data class ChangePasswordResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ChangePasswordResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateAuthCodeResponse : OperationResponse<AuthCodeResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateAuthCodeResponseSuccess(
    override val body: AuthCodeResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateAuthCodeResponse(),
      OperationResponseSuccess<AuthCodeResponseDto>

  @Serializable
  public data class CreateAuthCodeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateAuthCodeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ExchangeAuthCodeResponse : OperationResponse<LoginResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ExchangeAuthCodeResponseSuccess(
    override val body: LoginResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ExchangeAuthCodeResponse(),
      OperationResponseSuccess<LoginResponseDto>

  @Serializable
  public data class ExchangeAuthCodeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ExchangeAuthCodeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class LoginResponse : OperationResponse<LoginResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class LoginResponseSuccess(
    override val body: LoginResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LoginResponse(),
      OperationResponseSuccess<LoginResponseDto>

  @Serializable
  public data class LoginResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LoginResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class LogoutResponse : OperationResponse<LogoutResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class LogoutResponseSuccess(
    override val body: LogoutResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LogoutResponse(),
      OperationResponseSuccess<LogoutResponseDto>

  @Serializable
  public data class LogoutResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LogoutResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ChangePinCodeResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ChangePinCodeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ChangePinCodeResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ChangePinCodeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ChangePinCodeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetupPinCodeResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetupPinCodeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetupPinCodeResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetupPinCodeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetupPinCodeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ResetPinCodeResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ResetPinCodeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ResetPinCodeResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ResetPinCodeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ResetPinCodeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class LockAuthSessionResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class LockAuthSessionResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LockAuthSessionResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class LockAuthSessionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LockAuthSessionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UnlockAuthSessionResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UnlockAuthSessionResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UnlockAuthSessionResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UnlockAuthSessionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UnlockAuthSessionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAuthStatusResponse : OperationResponse<AuthStatusResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAuthStatusResponseSuccess(
    override val body: AuthStatusResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAuthStatusResponse(),
      OperationResponseSuccess<AuthStatusResponseDto>

  @Serializable
  public data class GetAuthStatusResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAuthStatusResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ValidateAccessTokenResponse : OperationResponse<ValidateAccessTokenResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ValidateAccessTokenResponseSuccess(
    override val body: ValidateAccessTokenResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ValidateAccessTokenResponse(),
      OperationResponseSuccess<ValidateAccessTokenResponseDto>

  @Serializable
  public data class ValidateAccessTokenResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ValidateAccessTokenResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class StartOAuthResponse : OperationResponse<OAuthAuthorizeResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class StartOAuthResponseSuccess(
    override val body: OAuthAuthorizeResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : StartOAuthResponse(),
      OperationResponseSuccess<OAuthAuthorizeResponseDto>

  @Serializable
  public data class StartOAuthResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : StartOAuthResponse(),
      OperationResponseUnknownFailure

  public data class LogoutOAuthForm(
    public val logoutToken: String,
  )

  @Serializable
  public sealed class LogoutOAuthResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class LogoutOAuthResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LogoutOAuthResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class LogoutOAuthResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LogoutOAuthResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class FinishOAuthResponse : OperationResponse<LoginResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class FinishOAuthResponseSuccess(
    override val body: LoginResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : FinishOAuthResponse(),
      OperationResponseSuccess<LoginResponseDto>

  @Serializable
  public data class FinishOAuthResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : FinishOAuthResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class LinkOAuthAccountResponse : OperationResponse<UserAdminResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class LinkOAuthAccountResponseSuccess(
    override val body: UserAdminResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LinkOAuthAccountResponse(),
      OperationResponseSuccess<UserAdminResponseDto>

  @Serializable
  public data class LinkOAuthAccountResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LinkOAuthAccountResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RedirectOAuthToMobileResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RedirectOAuthToMobileResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RedirectOAuthToMobileResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class RedirectOAuthToMobileResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RedirectOAuthToMobileResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UnlinkOAuthAccountResponse : OperationResponse<UserAdminResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UnlinkOAuthAccountResponseSuccess(
    override val body: UserAdminResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UnlinkOAuthAccountResponse(),
      OperationResponseSuccess<UserAdminResponseDto>

  @Serializable
  public data class UnlinkOAuthAccountResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UnlinkOAuthAccountResponse(),
      OperationResponseUnknownFailure
}

public fun AuthenticationClient(configuration: ClientConfiguration = defaultClientConfiguration): AuthenticationClient = DefaultAuthenticationClient(configuration)

public class DefaultAuthenticationClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AuthenticationClient {
  override suspend fun signUpAdmin(request: SignUpDto): AuthenticationClient.SignUpAdminResponse {
    try {
      val response = configuration.client.post("auth/admin-sign-up") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> AuthenticationClient.SignUpAdminResponseSuccess(response.body<UserAdminResponseDto>(), response.headers)
        else -> AuthenticationClient.SignUpAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.SignUpAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun changePassword(request: ChangePasswordDto): AuthenticationClient.ChangePasswordResponse {
    try {
      val response = configuration.client.post("auth/change-password") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AuthenticationClient.ChangePasswordResponseSuccess(response.body<UserAdminResponseDto>(), response.headers)
        else -> AuthenticationClient.ChangePasswordResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.ChangePasswordResponseUnknownFailure(500)
    }
  }

  override suspend fun createAuthCode(request: AuthCodeCreateDto): AuthenticationClient.CreateAuthCodeResponse {
    try {
      val response = configuration.client.post("auth/code") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> AuthenticationClient.CreateAuthCodeResponseSuccess(response.body<AuthCodeResponseDto>(), response.headers)
        else -> AuthenticationClient.CreateAuthCodeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.CreateAuthCodeResponseUnknownFailure(500)
    }
  }

  override suspend fun exchangeAuthCode(request: AuthCodeExchangeDto): AuthenticationClient.ExchangeAuthCodeResponse {
    try {
      val response = configuration.client.post("auth/exchange") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> AuthenticationClient.ExchangeAuthCodeResponseSuccess(response.body<LoginResponseDto>(), response.headers)
        else -> AuthenticationClient.ExchangeAuthCodeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.ExchangeAuthCodeResponseUnknownFailure(500)
    }
  }

  override suspend fun login(request: LoginCredentialDto): AuthenticationClient.LoginResponse {
    try {
      val response = configuration.client.post("auth/login") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> AuthenticationClient.LoginResponseSuccess(response.body<LoginResponseDto>(), response.headers)
        else -> AuthenticationClient.LoginResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.LoginResponseUnknownFailure(500)
    }
  }

  override suspend fun logout(): AuthenticationClient.LogoutResponse {
    try {
      val response = configuration.client.post("auth/logout") {
      }
      return when (response.status.value) {
        200 -> AuthenticationClient.LogoutResponseSuccess(response.body<LogoutResponseDto>(), response.headers)
        else -> AuthenticationClient.LogoutResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.LogoutResponseUnknownFailure(500)
    }
  }

  override suspend fun changePinCode(request: PinCodeChangeDto): AuthenticationClient.ChangePinCodeResponse {
    try {
      val response = configuration.client.put("auth/pin-code") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> AuthenticationClient.ChangePinCodeResponseSuccess(response.headers)
        else -> AuthenticationClient.ChangePinCodeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.ChangePinCodeResponseUnknownFailure(500)
    }
  }

  override suspend fun setupPinCode(request: PinCodeSetupDto): AuthenticationClient.SetupPinCodeResponse {
    try {
      val response = configuration.client.post("auth/pin-code") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> AuthenticationClient.SetupPinCodeResponseSuccess(response.headers)
        else -> AuthenticationClient.SetupPinCodeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.SetupPinCodeResponseUnknownFailure(500)
    }
  }

  override suspend fun resetPinCode(request: PinCodeResetDto): AuthenticationClient.ResetPinCodeResponse {
    try {
      val response = configuration.client.delete("auth/pin-code") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> AuthenticationClient.ResetPinCodeResponseSuccess(response.headers)
        else -> AuthenticationClient.ResetPinCodeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.ResetPinCodeResponseUnknownFailure(500)
    }
  }

  override suspend fun lockAuthSession(): AuthenticationClient.LockAuthSessionResponse {
    try {
      val response = configuration.client.post("auth/session/lock") {
      }
      return when (response.status.value) {
        204 -> AuthenticationClient.LockAuthSessionResponseSuccess(response.headers)
        else -> AuthenticationClient.LockAuthSessionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.LockAuthSessionResponseUnknownFailure(500)
    }
  }

  override suspend fun unlockAuthSession(request: SessionUnlockDto): AuthenticationClient.UnlockAuthSessionResponse {
    try {
      val response = configuration.client.post("auth/session/unlock") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> AuthenticationClient.UnlockAuthSessionResponseSuccess(response.headers)
        else -> AuthenticationClient.UnlockAuthSessionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.UnlockAuthSessionResponseUnknownFailure(500)
    }
  }

  override suspend fun getAuthStatus(): AuthenticationClient.GetAuthStatusResponse {
    try {
      val response = configuration.client.`get`("auth/status") {
      }
      return when (response.status.value) {
        200 -> AuthenticationClient.GetAuthStatusResponseSuccess(response.body<AuthStatusResponseDto>(), response.headers)
        else -> AuthenticationClient.GetAuthStatusResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.GetAuthStatusResponseUnknownFailure(500)
    }
  }

  override suspend fun validateAccessToken(): AuthenticationClient.ValidateAccessTokenResponse {
    try {
      val response = configuration.client.post("auth/validateToken") {
      }
      return when (response.status.value) {
        200 -> AuthenticationClient.ValidateAccessTokenResponseSuccess(response.body<ValidateAccessTokenResponseDto>(), response.headers)
        else -> AuthenticationClient.ValidateAccessTokenResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.ValidateAccessTokenResponseUnknownFailure(500)
    }
  }

  override suspend fun startOAuth(request: OAuthConfigDto): AuthenticationClient.StartOAuthResponse {
    try {
      val response = configuration.client.post("oauth/authorize") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> AuthenticationClient.StartOAuthResponseSuccess(response.body<OAuthAuthorizeResponseDto>(), response.headers)
        else -> AuthenticationClient.StartOAuthResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.StartOAuthResponseUnknownFailure(500)
    }
  }

  override suspend fun logoutOAuth(form: AuthenticationClient.LogoutOAuthForm): AuthenticationClient.LogoutOAuthResponse {
    try {
      val response = configuration.client.post("oauth/backchannel-logout") {
        setBody(FormDataContent(Parameters.build {
        append("logout_token", form.logoutToken.toString())
        }))
      }
      return when (response.status.value) {
        200 -> AuthenticationClient.LogoutOAuthResponseSuccess(response.headers)
        else -> AuthenticationClient.LogoutOAuthResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.LogoutOAuthResponseUnknownFailure(500)
    }
  }

  override suspend fun finishOAuth(request: OAuthCallbackDto): AuthenticationClient.FinishOAuthResponse {
    try {
      val response = configuration.client.post("oauth/callback") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> AuthenticationClient.FinishOAuthResponseSuccess(response.body<LoginResponseDto>(), response.headers)
        else -> AuthenticationClient.FinishOAuthResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.FinishOAuthResponseUnknownFailure(500)
    }
  }

  override suspend fun linkOAuthAccount(request: OAuthCallbackDto): AuthenticationClient.LinkOAuthAccountResponse {
    try {
      val response = configuration.client.post("oauth/link") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AuthenticationClient.LinkOAuthAccountResponseSuccess(response.body<UserAdminResponseDto>(), response.headers)
        else -> AuthenticationClient.LinkOAuthAccountResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.LinkOAuthAccountResponseUnknownFailure(500)
    }
  }

  override suspend fun redirectOAuthToMobile(): AuthenticationClient.RedirectOAuthToMobileResponse {
    try {
      val response = configuration.client.`get`("oauth/mobile-redirect") {
      }
      return when (response.status.value) {
        200 -> AuthenticationClient.RedirectOAuthToMobileResponseSuccess(response.headers)
        else -> AuthenticationClient.RedirectOAuthToMobileResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.RedirectOAuthToMobileResponseUnknownFailure(500)
    }
  }

  override suspend fun unlinkOAuthAccount(): AuthenticationClient.UnlinkOAuthAccountResponse {
    try {
      val response = configuration.client.post("oauth/unlink") {
      }
      return when (response.status.value) {
        200 -> AuthenticationClient.UnlinkOAuthAccountResponseSuccess(response.body<UserAdminResponseDto>(), response.headers)
        else -> AuthenticationClient.UnlinkOAuthAccountResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AuthenticationClient.UnlinkOAuthAccountResponseUnknownFailure(500)
    }
  }
}
