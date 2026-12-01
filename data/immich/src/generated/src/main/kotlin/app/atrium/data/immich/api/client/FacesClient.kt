package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetFaceCreateDto
import app.atrium.`data`.immich.api.model.AssetFaceDeleteDto
import app.atrium.`data`.immich.api.model.AssetFaceResponseDto
import app.atrium.`data`.immich.api.model.FaceDto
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
import io.ktor.http.encodeURLPathPart
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface FacesClient {
  /**
   * Retrieve faces for asset
   */
  public suspend fun getFaces(id: String): GetFacesResponse

  /**
   * Create a face
   */
  public suspend fun createFace(request: AssetFaceCreateDto): CreateFaceResponse

  /**
   * Re-assign a face to another person
   */
  public suspend fun reassignFacesById(request: FaceDto, id: String): ReassignFacesByIdResponse

  /**
   * Delete a face
   */
  public suspend fun deleteFace(request: AssetFaceDeleteDto, id: String): DeleteFaceResponse

  @Serializable
  public sealed class GetFacesResponse : OperationResponse<List<AssetFaceResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetFacesResponseSuccess(
    override val body: List<AssetFaceResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFacesResponse(),
      OperationResponseSuccess<List<AssetFaceResponseDto>>

  @Serializable
  public data class GetFacesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFacesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateFaceResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateFaceResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateFaceResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateFaceResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateFaceResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ReassignFacesByIdResponse : OperationResponse<PersonResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ReassignFacesByIdResponseSuccess(
    override val body: PersonResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReassignFacesByIdResponse(),
      OperationResponseSuccess<PersonResponseDto>

  @Serializable
  public data class ReassignFacesByIdResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReassignFacesByIdResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteFaceResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteFaceResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFaceResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteFaceResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFaceResponse(),
      OperationResponseUnknownFailure
}

public fun FacesClient(configuration: ClientConfiguration = defaultClientConfiguration): FacesClient = DefaultFacesClient(configuration)

public class DefaultFacesClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : FacesClient {
  override suspend fun getFaces(id: String): FacesClient.GetFacesResponse {
    try {
      val response = configuration.client.`get`("faces") {
        url {
          parameters.append("id", id)
        }
      }
      return when (response.status.value) {
        200 -> FacesClient.GetFacesResponseSuccess(response.body<List<AssetFaceResponseDto>>(), response.headers)
        else -> FacesClient.GetFacesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FacesClient.GetFacesResponseUnknownFailure(500)
    }
  }

  override suspend fun createFace(request: AssetFaceCreateDto): FacesClient.CreateFaceResponse {
    try {
      val response = configuration.client.post("faces") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> FacesClient.CreateFaceResponseSuccess(response.headers)
        else -> FacesClient.CreateFaceResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FacesClient.CreateFaceResponseUnknownFailure(500)
    }
  }

  override suspend fun reassignFacesById(request: FaceDto, id: String): FacesClient.ReassignFacesByIdResponse {
    try {
      val response = configuration.client.put("faces/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> FacesClient.ReassignFacesByIdResponseSuccess(response.body<PersonResponseDto>(), response.headers)
        else -> FacesClient.ReassignFacesByIdResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FacesClient.ReassignFacesByIdResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteFace(request: AssetFaceDeleteDto, id: String): FacesClient.DeleteFaceResponse {
    try {
      val response = configuration.client.delete("faces/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> FacesClient.DeleteFaceResponseSuccess(response.headers)
        else -> FacesClient.DeleteFaceResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FacesClient.DeleteFaceResponseUnknownFailure(500)
    }
  }
}
