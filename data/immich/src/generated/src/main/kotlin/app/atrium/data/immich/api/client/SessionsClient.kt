package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.SessionCreateDto
import app.atrium.`data`.immich.api.model.SessionCreateResponseDto
import app.atrium.`data`.immich.api.model.SessionResponseDto
import app.atrium.`data`.immich.api.model.SessionUpdateDto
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
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface SessionsClient {
  /**
   * Retrieve sessions
   */
  public suspend fun getSessions(): GetSessionsResponse

  /**
   * Create a session
   */
  public suspend fun createSession(request: SessionCreateDto): CreateSessionResponse

  /**
   * Delete all sessions
   */
  public suspend fun deleteAllSessions(): DeleteAllSessionsResponse

  /**
   * Update a session
   */
  public suspend fun updateSession(request: SessionUpdateDto, id: String): UpdateSessionResponse

  /**
   * Delete a session
   */
  public suspend fun deleteSession(id: String): DeleteSessionResponse

  /**
   * Lock a session
   */
  public suspend fun lockSession(id: String): LockSessionResponse

  @Serializable
  public sealed class GetSessionsResponse : OperationResponse<List<SessionResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSessionsResponseSuccess(
    override val body: List<SessionResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSessionsResponse(),
      OperationResponseSuccess<List<SessionResponseDto>>

  @Serializable
  public data class GetSessionsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSessionsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateSessionResponse : OperationResponse<SessionCreateResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateSessionResponseSuccess(
    override val body: SessionCreateResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateSessionResponse(),
      OperationResponseSuccess<SessionCreateResponseDto>

  @Serializable
  public data class CreateSessionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateSessionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteAllSessionsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteAllSessionsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAllSessionsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteAllSessionsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAllSessionsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateSessionResponse : OperationResponse<SessionResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateSessionResponseSuccess(
    override val body: SessionResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateSessionResponse(),
      OperationResponseSuccess<SessionResponseDto>

  @Serializable
  public data class UpdateSessionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateSessionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteSessionResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteSessionResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteSessionResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteSessionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteSessionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class LockSessionResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class LockSessionResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LockSessionResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class LockSessionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LockSessionResponse(),
      OperationResponseUnknownFailure
}

public fun SessionsClient(configuration: ClientConfiguration = defaultClientConfiguration): SessionsClient = DefaultSessionsClient(configuration)

public class DefaultSessionsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : SessionsClient {
  override suspend fun getSessions(): SessionsClient.GetSessionsResponse {
    try {
      val response = configuration.client.`get`("sessions") {
      }
      return when (response.status.value) {
        200 -> SessionsClient.GetSessionsResponseSuccess(response.body<List<SessionResponseDto>>(), response.headers)
        else -> SessionsClient.GetSessionsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SessionsClient.GetSessionsResponseUnknownFailure(500)
    }
  }

  override suspend fun createSession(request: SessionCreateDto): SessionsClient.CreateSessionResponse {
    try {
      val response = configuration.client.post("sessions") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> SessionsClient.CreateSessionResponseSuccess(response.body<SessionCreateResponseDto>(), response.headers)
        else -> SessionsClient.CreateSessionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SessionsClient.CreateSessionResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteAllSessions(): SessionsClient.DeleteAllSessionsResponse {
    try {
      val response = configuration.client.delete("sessions") {
      }
      return when (response.status.value) {
        204 -> SessionsClient.DeleteAllSessionsResponseSuccess(response.headers)
        else -> SessionsClient.DeleteAllSessionsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SessionsClient.DeleteAllSessionsResponseUnknownFailure(500)
    }
  }

  override suspend fun updateSession(request: SessionUpdateDto, id: String): SessionsClient.UpdateSessionResponse {
    try {
      val response = configuration.client.put("sessions/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> SessionsClient.UpdateSessionResponseSuccess(response.body<SessionResponseDto>(), response.headers)
        else -> SessionsClient.UpdateSessionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SessionsClient.UpdateSessionResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteSession(id: String): SessionsClient.DeleteSessionResponse {
    try {
      val response = configuration.client.delete("sessions/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> SessionsClient.DeleteSessionResponseSuccess(response.headers)
        else -> SessionsClient.DeleteSessionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SessionsClient.DeleteSessionResponseUnknownFailure(500)
    }
  }

  override suspend fun lockSession(id: String): SessionsClient.LockSessionResponse {
    try {
      val response = configuration.client.post("sessions/{id}/lock".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> SessionsClient.LockSessionResponseSuccess(response.headers)
        else -> SessionsClient.LockSessionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SessionsClient.LockSessionResponseUnknownFailure(500)
    }
  }
}
