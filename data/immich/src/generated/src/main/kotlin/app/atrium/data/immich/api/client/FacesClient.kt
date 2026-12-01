package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetFaceCreateDto
import app.atrium.`data`.immich.api.model.AssetFaceResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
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
}
