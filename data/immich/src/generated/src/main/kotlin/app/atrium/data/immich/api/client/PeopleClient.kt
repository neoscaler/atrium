package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetFaceUpdateDto
import app.atrium.`data`.immich.api.model.BulkIdResponseDto
import app.atrium.`data`.immich.api.model.MergePersonDto
import app.atrium.`data`.immich.api.model.PeopleDeleteDto
import app.atrium.`data`.immich.api.model.PeopleResponseDto
import app.atrium.`data`.immich.api.model.PeopleUpdateDto
import app.atrium.`data`.immich.api.model.PeopleUsersUpsertDto
import app.atrium.`data`.immich.api.model.PersonCreateDto
import app.atrium.`data`.immich.api.model.PersonDeleteDto
import app.atrium.`data`.immich.api.model.PersonResponseDto
import app.atrium.`data`.immich.api.model.PersonStatisticsResponseDto
import app.atrium.`data`.immich.api.model.PersonUpdateDto
import app.atrium.`data`.immich.api.model.PersonUserRole
import app.atrium.`data`.immich.api.model.SharingDirection
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Boolean
import kotlin.ByteArray
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonElement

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

  /**
   * Merge people
   */
  public suspend fun mergePeople(request: MergePersonDto): MergePeopleResponse

  /**
   * Get people access
   */
  public suspend fun getUsersForPeople(
    direction: SharingDirection? = null,
    personId: String? = null,
    role: PersonUserRole? = null,
    sharedById: String? = null,
    sharedWithId: String? = null,
  ): GetUsersForPeopleResponse

  /**
   * Upsert user access
   */
  public suspend fun upsertPeopleUsers(request: PeopleUsersUpsertDto): UpsertPeopleUsersResponse

  /**
   * Remove users from people
   */
  public suspend fun removeUsersFromPeople(request: List<JsonElement>): RemoveUsersFromPeopleResponse

  /**
   * Get a person
   */
  public suspend fun getPerson(id: String): GetPersonResponse

  /**
   * Update person
   */
  public suspend fun updatePerson(request: PersonUpdateDto, id: String): UpdatePersonResponse

  /**
   * Delete person
   */
  public suspend fun deletePerson(request: PersonDeleteDto, id: String): DeletePersonResponse

  /**
   * Merge people
   */
  public suspend fun mergePersonLegacy(request: MergePersonDto, id: String): MergePersonLegacyResponse

  /**
   * Reassign faces
   */
  public suspend fun reassignFaces(request: AssetFaceUpdateDto, id: String): ReassignFacesResponse

  /**
   * Get person statistics
   */
  public suspend fun getPersonStatistics(id: String): GetPersonStatisticsResponse

  /**
   * Get person thumbnail
   */
  public suspend fun getPersonThumbnail(id: String): GetPersonThumbnailResponse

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

  @Serializable
  public sealed class MergePeopleResponse : OperationResponse<List<BulkIdResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class MergePeopleResponseSuccess(
    override val body: List<BulkIdResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MergePeopleResponse(),
      OperationResponseSuccess<List<BulkIdResponseDto>>

  @Serializable
  public data class MergePeopleResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MergePeopleResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUsersForPeopleResponse : OperationResponse<List<JsonElement>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUsersForPeopleResponseSuccess(
    override val body: List<JsonElement>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUsersForPeopleResponse(),
      OperationResponseSuccess<List<JsonElement>>

  @Serializable
  public data class GetUsersForPeopleResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUsersForPeopleResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpsertPeopleUsersResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpsertPeopleUsersResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpsertPeopleUsersResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpsertPeopleUsersResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpsertPeopleUsersResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RemoveUsersFromPeopleResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RemoveUsersFromPeopleResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveUsersFromPeopleResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class RemoveUsersFromPeopleResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveUsersFromPeopleResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPersonResponse : OperationResponse<PersonResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPersonResponseSuccess(
    override val body: PersonResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPersonResponse(),
      OperationResponseSuccess<PersonResponseDto>

  @Serializable
  public data class GetPersonResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPersonResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdatePersonResponse : OperationResponse<PersonResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdatePersonResponseSuccess(
    override val body: PersonResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePersonResponse(),
      OperationResponseSuccess<PersonResponseDto>

  @Serializable
  public data class UpdatePersonResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePersonResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeletePersonResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeletePersonResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePersonResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeletePersonResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePersonResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class MergePersonLegacyResponse : OperationResponse<List<BulkIdResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class MergePersonLegacyResponseSuccess(
    override val body: List<BulkIdResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MergePersonLegacyResponse(),
      OperationResponseSuccess<List<BulkIdResponseDto>>

  @Serializable
  public data class MergePersonLegacyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MergePersonLegacyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ReassignFacesResponse : OperationResponse<List<PersonResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ReassignFacesResponseSuccess(
    override val body: List<PersonResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReassignFacesResponse(),
      OperationResponseSuccess<List<PersonResponseDto>>

  @Serializable
  public data class ReassignFacesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReassignFacesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPersonStatisticsResponse : OperationResponse<PersonStatisticsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPersonStatisticsResponseSuccess(
    override val body: PersonStatisticsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPersonStatisticsResponse(),
      OperationResponseSuccess<PersonStatisticsResponseDto>

  @Serializable
  public data class GetPersonStatisticsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPersonStatisticsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPersonThumbnailResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPersonThumbnailResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPersonThumbnailResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class GetPersonThumbnailResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPersonThumbnailResponse(),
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

  override suspend fun mergePeople(request: MergePersonDto): PeopleClient.MergePeopleResponse {
    try {
      val response = configuration.client.post("people/merge") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> PeopleClient.MergePeopleResponseSuccess(response.body<List<BulkIdResponseDto>>(), response.headers)
        else -> PeopleClient.MergePeopleResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.MergePeopleResponseUnknownFailure(500)
    }
  }

  override suspend fun getUsersForPeople(
    direction: SharingDirection?,
    personId: String?,
    role: PersonUserRole?,
    sharedById: String?,
    sharedWithId: String?,
  ): PeopleClient.GetUsersForPeopleResponse {
    try {
      val response = configuration.client.`get`("people/users") {
        url {
          if (direction != null) {
            parameters.append("direction", direction.serialName())
          }
          if (personId != null) {
            parameters.append("personId", personId)
          }
          if (role != null) {
            parameters.append("role", role.serialName())
          }
          if (sharedById != null) {
            parameters.append("sharedById", sharedById)
          }
          if (sharedWithId != null) {
            parameters.append("sharedWithId", sharedWithId)
          }
        }
      }
      return when (response.status.value) {
        200 -> PeopleClient.GetUsersForPeopleResponseSuccess(response.body<List<JsonElement>>(), response.headers)
        else -> PeopleClient.GetUsersForPeopleResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.GetUsersForPeopleResponseUnknownFailure(500)
    }
  }

  override suspend fun upsertPeopleUsers(request: PeopleUsersUpsertDto): PeopleClient.UpsertPeopleUsersResponse {
    try {
      val response = configuration.client.put("people/users") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> PeopleClient.UpsertPeopleUsersResponseSuccess(response.headers)
        else -> PeopleClient.UpsertPeopleUsersResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.UpsertPeopleUsersResponseUnknownFailure(500)
    }
  }

  override suspend fun removeUsersFromPeople(request: List<JsonElement>): PeopleClient.RemoveUsersFromPeopleResponse {
    try {
      val response = configuration.client.delete("people/users") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> PeopleClient.RemoveUsersFromPeopleResponseSuccess(response.headers)
        else -> PeopleClient.RemoveUsersFromPeopleResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.RemoveUsersFromPeopleResponseUnknownFailure(500)
    }
  }

  override suspend fun getPerson(id: String): PeopleClient.GetPersonResponse {
    try {
      val response = configuration.client.`get`("people/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> PeopleClient.GetPersonResponseSuccess(response.body<PersonResponseDto>(), response.headers)
        else -> PeopleClient.GetPersonResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.GetPersonResponseUnknownFailure(500)
    }
  }

  override suspend fun updatePerson(request: PersonUpdateDto, id: String): PeopleClient.UpdatePersonResponse {
    try {
      val response = configuration.client.put("people/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> PeopleClient.UpdatePersonResponseSuccess(response.body<PersonResponseDto>(), response.headers)
        else -> PeopleClient.UpdatePersonResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.UpdatePersonResponseUnknownFailure(500)
    }
  }

  override suspend fun deletePerson(request: PersonDeleteDto, id: String): PeopleClient.DeletePersonResponse {
    try {
      val response = configuration.client.delete("people/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> PeopleClient.DeletePersonResponseSuccess(response.headers)
        else -> PeopleClient.DeletePersonResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.DeletePersonResponseUnknownFailure(500)
    }
  }

  override suspend fun mergePersonLegacy(request: MergePersonDto, id: String): PeopleClient.MergePersonLegacyResponse {
    try {
      val response = configuration.client.post("people/{id}/merge".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> PeopleClient.MergePersonLegacyResponseSuccess(response.body<List<BulkIdResponseDto>>(), response.headers)
        else -> PeopleClient.MergePersonLegacyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.MergePersonLegacyResponseUnknownFailure(500)
    }
  }

  override suspend fun reassignFaces(request: AssetFaceUpdateDto, id: String): PeopleClient.ReassignFacesResponse {
    try {
      val response = configuration.client.put("people/{id}/reassign".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> PeopleClient.ReassignFacesResponseSuccess(response.body<List<PersonResponseDto>>(), response.headers)
        else -> PeopleClient.ReassignFacesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.ReassignFacesResponseUnknownFailure(500)
    }
  }

  override suspend fun getPersonStatistics(id: String): PeopleClient.GetPersonStatisticsResponse {
    try {
      val response = configuration.client.`get`("people/{id}/statistics".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> PeopleClient.GetPersonStatisticsResponseSuccess(response.body<PersonStatisticsResponseDto>(), response.headers)
        else -> PeopleClient.GetPersonStatisticsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.GetPersonStatisticsResponseUnknownFailure(500)
    }
  }

  override suspend fun getPersonThumbnail(id: String): PeopleClient.GetPersonThumbnailResponse {
    try {
      val response = configuration.client.`get`("people/{id}/thumbnail".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
      }
      return when (response.status.value) {
        200 -> PeopleClient.GetPersonThumbnailResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> PeopleClient.GetPersonThumbnailResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PeopleClient.GetPersonThumbnailResponseUnknownFailure(500)
    }
  }
}
