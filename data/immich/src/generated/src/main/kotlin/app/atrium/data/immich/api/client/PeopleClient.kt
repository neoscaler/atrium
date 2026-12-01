package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.BulkIdResponseDto
import app.atrium.`data`.immich.api.model.PeopleDeleteDto
import app.atrium.`data`.immich.api.model.PeopleResponseDto
import app.atrium.`data`.immich.api.model.PeopleUpdateDto
import app.atrium.`data`.immich.api.model.PersonCreateDto
import app.atrium.`data`.immich.api.model.PersonResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface PeopleClient {
  /**
   * Get all people
   */
  public suspend fun getAllPeople(
    closestAssetId: String? = null,
    closestPersonId: String? = null,
    isFavorite: Boolean? = null,
    isHidden: Boolean? = null,
    name: String? = null,
    page: Long? = 1,
    sharedById: String? = null,
    sharedWithId: String? = null,
    size: Long? = 500,
    withHidden: Boolean? = null,
  ): GetAllPeopleResponse

  /**
   * Update people
   */
  public suspend fun updatePeople(request: PeopleUpdateDto): UpdatePeopleResponse

  /**
   * Create a person
   */
  public suspend fun createPerson(request: PersonCreateDto): CreatePersonResponse

  /**
   * Delete people
   */
  public suspend fun deletePeople(request: PeopleDeleteDto): DeletePeopleResponse

  @Serializable
  public sealed class GetAllPeopleResponse : OperationResponse<PeopleResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAllPeopleResponseSuccess(
    override val body: PeopleResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAllPeopleResponse(),
      OperationResponseSuccess<PeopleResponseDto>

  @Serializable
  public data class GetAllPeopleResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAllPeopleResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdatePeopleResponse : OperationResponse<List<BulkIdResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdatePeopleResponseSuccess(
    override val body: List<BulkIdResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePeopleResponse(),
      OperationResponseSuccess<List<BulkIdResponseDto>>

  @Serializable
  public data class UpdatePeopleResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePeopleResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreatePersonResponse : OperationResponse<PersonResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreatePersonResponseSuccess(
    override val body: PersonResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreatePersonResponse(),
      OperationResponseSuccess<PersonResponseDto>

  @Serializable
  public data class CreatePersonResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreatePersonResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeletePeopleResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeletePeopleResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePeopleResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeletePeopleResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePeopleResponse(),
      OperationResponseUnknownFailure
}

public fun PeopleClient(configuration: ClientConfiguration = defaultClientConfiguration): PeopleClient = DefaultPeopleClient(configuration)

public class DefaultPeopleClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PeopleClient {
  override suspend fun getAllPeople(
    closestAssetId: String?,
    closestPersonId: String?,
    isFavorite: Boolean?,
    isHidden: Boolean?,
    name: String?,
    page: Long?,
    sharedById: String?,
    sharedWithId: String?,
    size: Long?,
    withHidden: Boolean?,
  ): PeopleClient.GetAllPeopleResponse {
    try {
      val response = configuration.client.`get`("people") {
        url {
          if (closestAssetId != null) {
            parameters.append("closestAssetId", closestAssetId)
          }
          if (closestPersonId != null) {
            parameters.append("closestPersonId", closestPersonId)
          }
          if (isFavorite != null) {
            parameters.append("isFavorite", isFavorite.toString())
          }
          if (isHidden != null) {
            parameters.append("isHidden", isHidden.toString())
          }
          if (name != null) {
            parameters.append("name", name)
          }
          if (page != null) {
            parameters.append("page", page.toString())
          }
          if (sharedById != null) {
            parameters.append("sharedById", sharedById)
          }
          if (sharedWithId != null) {
            parameters.append("sharedWithId", sharedWithId)
          }
          if (size != null) {
            parameters.append("size", size.toString())
          }
          if (withHidden != null) {
            parameters.append("withHidden", withHidden.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> PeopleClient.GetAllPeopleResponseSuccess(response.body<PeopleResponseDto>(), response.headers)
        else -> PeopleClient.GetAllPeopleResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.GetAllPeopleResponseUnknownFailure(500)
    }
  }

  override suspend fun updatePeople(request: PeopleUpdateDto): PeopleClient.UpdatePeopleResponse {
    try {
      val response = configuration.client.put("people") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> PeopleClient.UpdatePeopleResponseSuccess(response.body<List<BulkIdResponseDto>>(), response.headers)
        else -> PeopleClient.UpdatePeopleResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.UpdatePeopleResponseUnknownFailure(500)
    }
  }

  override suspend fun createPerson(request: PersonCreateDto): PeopleClient.CreatePersonResponse {
    try {
      val response = configuration.client.post("people") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> PeopleClient.CreatePersonResponseSuccess(response.body<PersonResponseDto>(), response.headers)
        else -> PeopleClient.CreatePersonResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.CreatePersonResponseUnknownFailure(500)
    }
  }

  override suspend fun deletePeople(request: PeopleDeleteDto): PeopleClient.DeletePeopleResponse {
    try {
      val response = configuration.client.delete("people") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> PeopleClient.DeletePeopleResponseSuccess(response.headers)
        else -> PeopleClient.DeletePeopleResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.DeletePeopleResponseUnknownFailure(500)
    }
  }
}
