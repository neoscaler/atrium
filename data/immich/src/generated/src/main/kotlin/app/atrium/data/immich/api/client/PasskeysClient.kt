package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.LoginResponseDto
import app.atrium.`data`.immich.api.model.PasskeyAuthenticationFinishDto
import app.atrium.`data`.immich.api.model.PasskeyAuthenticationOptionsDto
import app.atrium.`data`.immich.api.model.PasskeyRegistrationFinishDto
import app.atrium.`data`.immich.api.model.PasskeyRegistrationOptionsDto
import app.atrium.`data`.immich.api.model.PasskeyResponseDto
import app.atrium.`data`.immich.api.model.PasskeyUpdateDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.patch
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

public interface PasskeysClient {
  /**
   * Search passkeys
   */
  public suspend fun searchPasskeys(id: String? = null): SearchPasskeysResponse

  /**
   * Finish passkey authentication
   */
  public suspend fun finishAuthentication(request: PasskeyAuthenticationFinishDto): FinishAuthenticationResponse

  /**
   * Start passkey authentication
   */
  public suspend fun startAuthentication(): StartAuthenticationResponse

  /**
   * Finish passkey registration
   */
  public suspend fun finishRegistration(request: PasskeyRegistrationFinishDto): FinishRegistrationResponse

  /**
   * Start passkey registration
   */
  public suspend fun startRegistration(): StartRegistrationResponse

  /**
   * Retrieve a passkey
   */
  public suspend fun getPasskey(id: String): GetPasskeyResponse

  /**
   * Delete a passkey
   */
  public suspend fun deletePasskey(id: String): DeletePasskeyResponse

  /**
   * Update a passkey
   */
  public suspend fun updatePasskey(request: PasskeyUpdateDto, id: String): UpdatePasskeyResponse

  @Serializable
  public sealed class SearchPasskeysResponse : OperationResponse<List<PasskeyResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchPasskeysResponseSuccess(
    override val body: List<PasskeyResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPasskeysResponse(),
      OperationResponseSuccess<List<PasskeyResponseDto>>

  @Serializable
  public data class SearchPasskeysResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPasskeysResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class FinishAuthenticationResponse : OperationResponse<LoginResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class FinishAuthenticationResponseSuccess(
    override val body: LoginResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : FinishAuthenticationResponse(),
      OperationResponseSuccess<LoginResponseDto>

  @Serializable
  public data class FinishAuthenticationResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : FinishAuthenticationResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class StartAuthenticationResponse : OperationResponse<PasskeyAuthenticationOptionsDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class StartAuthenticationResponseSuccess(
    override val body: PasskeyAuthenticationOptionsDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : StartAuthenticationResponse(),
      OperationResponseSuccess<PasskeyAuthenticationOptionsDto>

  @Serializable
  public data class StartAuthenticationResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : StartAuthenticationResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class FinishRegistrationResponse : OperationResponse<PasskeyResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class FinishRegistrationResponseSuccess(
    override val body: PasskeyResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : FinishRegistrationResponse(),
      OperationResponseSuccess<PasskeyResponseDto>

  @Serializable
  public data class FinishRegistrationResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : FinishRegistrationResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class StartRegistrationResponse : OperationResponse<PasskeyRegistrationOptionsDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class StartRegistrationResponseSuccess(
    override val body: PasskeyRegistrationOptionsDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : StartRegistrationResponse(),
      OperationResponseSuccess<PasskeyRegistrationOptionsDto>

  @Serializable
  public data class StartRegistrationResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : StartRegistrationResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPasskeyResponse : OperationResponse<PasskeyResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPasskeyResponseSuccess(
    override val body: PasskeyResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPasskeyResponse(),
      OperationResponseSuccess<PasskeyResponseDto>

  @Serializable
  public data class GetPasskeyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPasskeyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeletePasskeyResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeletePasskeyResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePasskeyResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeletePasskeyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePasskeyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdatePasskeyResponse : OperationResponse<PasskeyResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdatePasskeyResponseSuccess(
    override val body: PasskeyResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePasskeyResponse(),
      OperationResponseSuccess<PasskeyResponseDto>

  @Serializable
  public data class UpdatePasskeyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePasskeyResponse(),
      OperationResponseUnknownFailure
}

public fun PasskeysClient(configuration: ClientConfiguration = defaultClientConfiguration): PasskeysClient = DefaultPasskeysClient(configuration)

public class DefaultPasskeysClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PasskeysClient {
  override suspend fun searchPasskeys(id: String?): PasskeysClient.SearchPasskeysResponse {
    try {
      val response = configuration.client.`get`("passkeys") {
        url {
          if (id != null) {
            parameters.append("id", id)
          }
        }
      }
      return when (response.status.value) {
        200 -> PasskeysClient.SearchPasskeysResponseSuccess(response.body<List<PasskeyResponseDto>>(), response.headers)
        else -> PasskeysClient.SearchPasskeysResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PasskeysClient.SearchPasskeysResponseUnknownFailure(500)
    }
  }

  override suspend fun finishAuthentication(request: PasskeyAuthenticationFinishDto): PasskeysClient.FinishAuthenticationResponse {
    try {
      val response = configuration.client.post("passkeys/authentication/finish") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> PasskeysClient.FinishAuthenticationResponseSuccess(response.body<LoginResponseDto>(), response.headers)
        else -> PasskeysClient.FinishAuthenticationResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PasskeysClient.FinishAuthenticationResponseUnknownFailure(500)
    }
  }

  override suspend fun startAuthentication(): PasskeysClient.StartAuthenticationResponse {
    try {
      val response = configuration.client.post("passkeys/authentication/start") {
      }
      return when (response.status.value) {
        200 -> PasskeysClient.StartAuthenticationResponseSuccess(response.body<PasskeyAuthenticationOptionsDto>(), response.headers)
        else -> PasskeysClient.StartAuthenticationResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PasskeysClient.StartAuthenticationResponseUnknownFailure(500)
    }
  }

  override suspend fun finishRegistration(request: PasskeyRegistrationFinishDto): PasskeysClient.FinishRegistrationResponse {
    try {
      val response = configuration.client.post("passkeys/registration/finish") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> PasskeysClient.FinishRegistrationResponseSuccess(response.body<PasskeyResponseDto>(), response.headers)
        else -> PasskeysClient.FinishRegistrationResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PasskeysClient.FinishRegistrationResponseUnknownFailure(500)
    }
  }

  override suspend fun startRegistration(): PasskeysClient.StartRegistrationResponse {
    try {
      val response = configuration.client.post("passkeys/registration/start") {
      }
      return when (response.status.value) {
        200 -> PasskeysClient.StartRegistrationResponseSuccess(response.body<PasskeyRegistrationOptionsDto>(), response.headers)
        else -> PasskeysClient.StartRegistrationResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PasskeysClient.StartRegistrationResponseUnknownFailure(500)
    }
  }

  override suspend fun getPasskey(id: String): PasskeysClient.GetPasskeyResponse {
    try {
      val response = configuration.client.`get`("passkeys/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> PasskeysClient.GetPasskeyResponseSuccess(response.body<PasskeyResponseDto>(), response.headers)
        else -> PasskeysClient.GetPasskeyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PasskeysClient.GetPasskeyResponseUnknownFailure(500)
    }
  }

  override suspend fun deletePasskey(id: String): PasskeysClient.DeletePasskeyResponse {
    try {
      val response = configuration.client.delete("passkeys/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> PasskeysClient.DeletePasskeyResponseSuccess(response.headers)
        else -> PasskeysClient.DeletePasskeyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PasskeysClient.DeletePasskeyResponseUnknownFailure(500)
    }
  }

  override suspend fun updatePasskey(request: PasskeyUpdateDto, id: String): PasskeysClient.UpdatePasskeyResponse {
    try {
      val response = configuration.client.patch("passkeys/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> PasskeysClient.UpdatePasskeyResponseSuccess(response.body<PasskeyResponseDto>(), response.headers)
        else -> PasskeysClient.UpdatePasskeyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PasskeysClient.UpdatePasskeyResponseUnknownFailure(500)
    }
  }
}
