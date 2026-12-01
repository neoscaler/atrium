package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AlbumResponseDto
import app.atrium.`data`.immich.api.model.BulkIdResponseDto
import app.atrium.`data`.immich.api.model.BulkIdsDto
import app.atrium.`data`.immich.api.model.CreateAlbumDto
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
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface AlbumsClient {
  /**
   * List all albums
   */
  public suspend fun getAllAlbums(
    assetId: String? = null,
    id: String? = null,
    isOwned: Boolean? = null,
    isShared: Boolean? = null,
    name: String? = null,
  ): GetAllAlbumsResponse

  /**
   * Create an album
   */
  public suspend fun createAlbum(request: CreateAlbumDto): CreateAlbumResponse

  /**
   * Add assets to an album
   */
  public suspend fun addAssetsToAlbum(request: BulkIdsDto, id: String): AddAssetsToAlbumResponse

  /**
   * Remove assets from an album
   */
  public suspend fun removeAssetFromAlbum(request: BulkIdsDto, id: String): RemoveAssetFromAlbumResponse

  @Serializable
  public sealed class GetAllAlbumsResponse : OperationResponse<List<AlbumResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAllAlbumsResponseSuccess(
    override val body: List<AlbumResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAllAlbumsResponse(),
      OperationResponseSuccess<List<AlbumResponseDto>>

  @Serializable
  public data class GetAllAlbumsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAllAlbumsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateAlbumResponse : OperationResponse<AlbumResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateAlbumResponseSuccess(
    override val body: AlbumResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateAlbumResponse(),
      OperationResponseSuccess<AlbumResponseDto>

  @Serializable
  public data class CreateAlbumResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateAlbumResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class AddAssetsToAlbumResponse : OperationResponse<List<BulkIdResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AddAssetsToAlbumResponseSuccess(
    override val body: List<BulkIdResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AddAssetsToAlbumResponse(),
      OperationResponseSuccess<List<BulkIdResponseDto>>

  @Serializable
  public data class AddAssetsToAlbumResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AddAssetsToAlbumResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RemoveAssetFromAlbumResponse : OperationResponse<List<BulkIdResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RemoveAssetFromAlbumResponseSuccess(
    override val body: List<BulkIdResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveAssetFromAlbumResponse(),
      OperationResponseSuccess<List<BulkIdResponseDto>>

  @Serializable
  public data class RemoveAssetFromAlbumResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveAssetFromAlbumResponse(),
      OperationResponseUnknownFailure
}

public fun AlbumsClient(configuration: ClientConfiguration = defaultClientConfiguration): AlbumsClient = DefaultAlbumsClient(configuration)

public class DefaultAlbumsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AlbumsClient {
  override suspend fun getAllAlbums(
    assetId: String?,
    id: String?,
    isOwned: Boolean?,
    isShared: Boolean?,
    name: String?,
  ): AlbumsClient.GetAllAlbumsResponse {
    try {
      val response = configuration.client.`get`("albums") {
        url {
          if (assetId != null) {
            parameters.append("assetId", assetId)
          }
          if (id != null) {
            parameters.append("id", id)
          }
          if (isOwned != null) {
            parameters.append("isOwned", isOwned.toString())
          }
          if (isShared != null) {
            parameters.append("isShared", isShared.toString())
          }
          if (name != null) {
            parameters.append("name", name)
          }
        }
      }
      return when (response.status.value) {
        200 -> AlbumsClient.GetAllAlbumsResponseSuccess(response.body<List<AlbumResponseDto>>(), response.headers)
        else -> AlbumsClient.GetAllAlbumsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.GetAllAlbumsResponseUnknownFailure(500)
    }
  }

  override suspend fun createAlbum(request: CreateAlbumDto): AlbumsClient.CreateAlbumResponse {
    try {
      val response = configuration.client.post("albums") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> AlbumsClient.CreateAlbumResponseSuccess(response.body<AlbumResponseDto>(), response.headers)
        else -> AlbumsClient.CreateAlbumResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.CreateAlbumResponseUnknownFailure(500)
    }
  }

  override suspend fun addAssetsToAlbum(request: BulkIdsDto, id: String): AlbumsClient.AddAssetsToAlbumResponse {
    try {
      val response = configuration.client.put("albums/{id}/assets".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AlbumsClient.AddAssetsToAlbumResponseSuccess(response.body<List<BulkIdResponseDto>>(), response.headers)
        else -> AlbumsClient.AddAssetsToAlbumResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.AddAssetsToAlbumResponseUnknownFailure(500)
    }
  }

  override suspend fun removeAssetFromAlbum(request: BulkIdsDto, id: String): AlbumsClient.RemoveAssetFromAlbumResponse {
    try {
      val response = configuration.client.delete("albums/{id}/assets".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AlbumsClient.RemoveAssetFromAlbumResponseSuccess(response.body<List<BulkIdResponseDto>>(), response.headers)
        else -> AlbumsClient.RemoveAssetFromAlbumResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.RemoveAssetFromAlbumResponseUnknownFailure(500)
    }
  }
}
