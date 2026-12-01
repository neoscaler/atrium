package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.CreateLibraryDto
import app.atrium.`data`.immich.api.model.LibraryResponseDto
import app.atrium.`data`.immich.api.model.LibraryStatsResponseDto
import app.atrium.`data`.immich.api.model.UpdateLibraryDto
import app.atrium.`data`.immich.api.model.ValidateLibraryDto
import app.atrium.`data`.immich.api.model.ValidateLibraryResponseDto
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

public interface LibrariesClient {
  /**
   * Retrieve libraries
   */
  public suspend fun getAllLibraries(): GetAllLibrariesResponse

  /**
   * Create a library
   */
  public suspend fun createLibrary(request: CreateLibraryDto): CreateLibraryResponse

  /**
   * Retrieve a library
   */
  public suspend fun getLibrary(id: String): GetLibraryResponse

  /**
   * Update a library
   */
  public suspend fun updateLibrary(request: UpdateLibraryDto, id: String): UpdateLibraryResponse

  /**
   * Delete a library
   */
  public suspend fun deleteLibrary(id: String): DeleteLibraryResponse

  /**
   * Scan a library
   */
  public suspend fun scanLibrary(id: String): ScanLibraryResponse

  /**
   * Retrieve library statistics
   */
  public suspend fun getLibraryStatistics(id: String): GetLibraryStatisticsResponse

  /**
   * Validate library settings
   */
  public suspend fun validate(request: ValidateLibraryDto, id: String): ValidateResponse

  @Serializable
  public sealed class GetAllLibrariesResponse : OperationResponse<List<LibraryResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAllLibrariesResponseSuccess(
    override val body: List<LibraryResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAllLibrariesResponse(),
      OperationResponseSuccess<List<LibraryResponseDto>>

  @Serializable
  public data class GetAllLibrariesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAllLibrariesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateLibraryResponse : OperationResponse<LibraryResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateLibraryResponseSuccess(
    override val body: LibraryResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateLibraryResponse(),
      OperationResponseSuccess<LibraryResponseDto>

  @Serializable
  public data class CreateLibraryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateLibraryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetLibraryResponse : OperationResponse<LibraryResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetLibraryResponseSuccess(
    override val body: LibraryResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetLibraryResponse(),
      OperationResponseSuccess<LibraryResponseDto>

  @Serializable
  public data class GetLibraryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetLibraryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateLibraryResponse : OperationResponse<LibraryResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateLibraryResponseSuccess(
    override val body: LibraryResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateLibraryResponse(),
      OperationResponseSuccess<LibraryResponseDto>

  @Serializable
  public data class UpdateLibraryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateLibraryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteLibraryResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteLibraryResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteLibraryResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteLibraryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteLibraryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ScanLibraryResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ScanLibraryResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ScanLibraryResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ScanLibraryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ScanLibraryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetLibraryStatisticsResponse : OperationResponse<LibraryStatsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetLibraryStatisticsResponseSuccess(
    override val body: LibraryStatsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetLibraryStatisticsResponse(),
      OperationResponseSuccess<LibraryStatsResponseDto>

  @Serializable
  public data class GetLibraryStatisticsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetLibraryStatisticsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ValidateResponse : OperationResponse<ValidateLibraryResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ValidateResponseSuccess(
    override val body: ValidateLibraryResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ValidateResponse(),
      OperationResponseSuccess<ValidateLibraryResponseDto>

  @Serializable
  public data class ValidateResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ValidateResponse(),
      OperationResponseUnknownFailure
}

public fun LibrariesClient(configuration: ClientConfiguration = defaultClientConfiguration): LibrariesClient = DefaultLibrariesClient(configuration)

public class DefaultLibrariesClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : LibrariesClient {
  override suspend fun getAllLibraries(): LibrariesClient.GetAllLibrariesResponse {
    try {
      val response = configuration.client.`get`("libraries") {
      }
      return when (response.status.value) {
        200 -> LibrariesClient.GetAllLibrariesResponseSuccess(response.body<List<LibraryResponseDto>>(), response.headers)
        else -> LibrariesClient.GetAllLibrariesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LibrariesClient.GetAllLibrariesResponseUnknownFailure(500)
    }
  }

  override suspend fun createLibrary(request: CreateLibraryDto): LibrariesClient.CreateLibraryResponse {
    try {
      val response = configuration.client.post("libraries") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> LibrariesClient.CreateLibraryResponseSuccess(response.body<LibraryResponseDto>(), response.headers)
        else -> LibrariesClient.CreateLibraryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LibrariesClient.CreateLibraryResponseUnknownFailure(500)
    }
  }

  override suspend fun getLibrary(id: String): LibrariesClient.GetLibraryResponse {
    try {
      val response = configuration.client.`get`("libraries/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> LibrariesClient.GetLibraryResponseSuccess(response.body<LibraryResponseDto>(), response.headers)
        else -> LibrariesClient.GetLibraryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LibrariesClient.GetLibraryResponseUnknownFailure(500)
    }
  }

  override suspend fun updateLibrary(request: UpdateLibraryDto, id: String): LibrariesClient.UpdateLibraryResponse {
    try {
      val response = configuration.client.put("libraries/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> LibrariesClient.UpdateLibraryResponseSuccess(response.body<LibraryResponseDto>(), response.headers)
        else -> LibrariesClient.UpdateLibraryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LibrariesClient.UpdateLibraryResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteLibrary(id: String): LibrariesClient.DeleteLibraryResponse {
    try {
      val response = configuration.client.delete("libraries/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> LibrariesClient.DeleteLibraryResponseSuccess(response.headers)
        else -> LibrariesClient.DeleteLibraryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LibrariesClient.DeleteLibraryResponseUnknownFailure(500)
    }
  }

  override suspend fun scanLibrary(id: String): LibrariesClient.ScanLibraryResponse {
    try {
      val response = configuration.client.post("libraries/{id}/scan".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> LibrariesClient.ScanLibraryResponseSuccess(response.headers)
        else -> LibrariesClient.ScanLibraryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LibrariesClient.ScanLibraryResponseUnknownFailure(500)
    }
  }

  override suspend fun getLibraryStatistics(id: String): LibrariesClient.GetLibraryStatisticsResponse {
    try {
      val response = configuration.client.`get`("libraries/{id}/statistics".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> LibrariesClient.GetLibraryStatisticsResponseSuccess(response.body<LibraryStatsResponseDto>(), response.headers)
        else -> LibrariesClient.GetLibraryStatisticsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LibrariesClient.GetLibraryStatisticsResponseUnknownFailure(500)
    }
  }

  override suspend fun validate(request: ValidateLibraryDto, id: String): LibrariesClient.ValidateResponse {
    try {
      val response = configuration.client.post("libraries/{id}/validate".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> LibrariesClient.ValidateResponseSuccess(response.body<ValidateLibraryResponseDto>(), response.headers)
        else -> LibrariesClient.ValidateResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LibrariesClient.ValidateResponseUnknownFailure(500)
    }
  }
}
