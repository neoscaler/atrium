package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AddUsersDto
import app.atrium.`data`.immich.api.model.AlbumResponseDto
import app.atrium.`data`.immich.api.model.AlbumStatisticsResponseDto
import app.atrium.`data`.immich.api.model.AlbumsAddAssetsDto
import app.atrium.`data`.immich.api.model.AlbumsAddAssetsResponseDto
import app.atrium.`data`.immich.api.model.BulkIdResponseDto
import app.atrium.`data`.immich.api.model.BulkIdsDto
import app.atrium.`data`.immich.api.model.CreateAlbumDto
import app.atrium.`data`.immich.api.model.MapMarkerResponseDto
import app.atrium.`data`.immich.api.model.UpdateAlbumDto
import app.atrium.`data`.immich.api.model.UpdateAlbumUserDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.patch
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
import kotlin.Unit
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
   * Add assets to albums
   */
  public suspend fun addAssetsToAlbums(request: AlbumsAddAssetsDto): AddAssetsToAlbumsResponse

  /**
   * Retrieve album statistics
   */
  public suspend fun getAlbumStatistics(): GetAlbumStatisticsResponse

  /**
   * Retrieve an album
   */
  public suspend fun getAlbumInfo(
    id: String,
    key: String? = null,
    slug: String? = null,
  ): GetAlbumInfoResponse

  /**
   * Delete an album
   */
  public suspend fun deleteAlbum(id: String): DeleteAlbumResponse

  /**
   * Update an album
   */
  public suspend fun updateAlbumInfo(request: UpdateAlbumDto, id: String): UpdateAlbumInfoResponse

  /**
   * Add assets to an album
   */
  public suspend fun addAssetsToAlbum(request: BulkIdsDto, id: String): AddAssetsToAlbumResponse

  /**
   * Remove assets from an album
   */
  public suspend fun removeAssetFromAlbum(request: BulkIdsDto, id: String): RemoveAssetFromAlbumResponse

  /**
   * Retrieve album map markers
   */
  public suspend fun getAlbumMapMarkers(
    id: String,
    key: String? = null,
    slug: String? = null,
  ): GetAlbumMapMarkersResponse

  /**
   * Update user role
   */
  public suspend fun updateAlbumUser(
    request: UpdateAlbumUserDto,
    id: String,
    userId: String,
  ): UpdateAlbumUserResponse

  /**
   * Remove user from album
   */
  public suspend fun removeUserFromAlbum(id: String, userId: String): RemoveUserFromAlbumResponse

  /**
   * Share album with users
   */
  public suspend fun addUsersToAlbum(request: AddUsersDto, id: String): AddUsersToAlbumResponse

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
  public sealed class AddAssetsToAlbumsResponse : OperationResponse<AlbumsAddAssetsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AddAssetsToAlbumsResponseSuccess(
    override val body: AlbumsAddAssetsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AddAssetsToAlbumsResponse(),
      OperationResponseSuccess<AlbumsAddAssetsResponseDto>

  @Serializable
  public data class AddAssetsToAlbumsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AddAssetsToAlbumsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAlbumStatisticsResponse : OperationResponse<AlbumStatisticsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAlbumStatisticsResponseSuccess(
    override val body: AlbumStatisticsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAlbumStatisticsResponse(),
      OperationResponseSuccess<AlbumStatisticsResponseDto>

  @Serializable
  public data class GetAlbumStatisticsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAlbumStatisticsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAlbumInfoResponse : OperationResponse<AlbumResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAlbumInfoResponseSuccess(
    override val body: AlbumResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAlbumInfoResponse(),
      OperationResponseSuccess<AlbumResponseDto>

  @Serializable
  public data class GetAlbumInfoResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAlbumInfoResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteAlbumResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteAlbumResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAlbumResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteAlbumResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAlbumResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateAlbumInfoResponse : OperationResponse<AlbumResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateAlbumInfoResponseSuccess(
    override val body: AlbumResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAlbumInfoResponse(),
      OperationResponseSuccess<AlbumResponseDto>

  @Serializable
  public data class UpdateAlbumInfoResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAlbumInfoResponse(),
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

  @Serializable
  public sealed class GetAlbumMapMarkersResponse : OperationResponse<List<MapMarkerResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAlbumMapMarkersResponseSuccess(
    override val body: List<MapMarkerResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAlbumMapMarkersResponse(),
      OperationResponseSuccess<List<MapMarkerResponseDto>>

  @Serializable
  public data class GetAlbumMapMarkersResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAlbumMapMarkersResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateAlbumUserResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateAlbumUserResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAlbumUserResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateAlbumUserResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAlbumUserResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RemoveUserFromAlbumResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RemoveUserFromAlbumResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveUserFromAlbumResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class RemoveUserFromAlbumResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveUserFromAlbumResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class AddUsersToAlbumResponse : OperationResponse<AlbumResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AddUsersToAlbumResponseSuccess(
    override val body: AlbumResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AddUsersToAlbumResponse(),
      OperationResponseSuccess<AlbumResponseDto>

  @Serializable
  public data class AddUsersToAlbumResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AddUsersToAlbumResponse(),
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

  override suspend fun addAssetsToAlbums(request: AlbumsAddAssetsDto): AlbumsClient.AddAssetsToAlbumsResponse {
    try {
      val response = configuration.client.put("albums/assets") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AlbumsClient.AddAssetsToAlbumsResponseSuccess(response.body<AlbumsAddAssetsResponseDto>(), response.headers)
        else -> AlbumsClient.AddAssetsToAlbumsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.AddAssetsToAlbumsResponseUnknownFailure(500)
    }
  }

  override suspend fun getAlbumStatistics(): AlbumsClient.GetAlbumStatisticsResponse {
    try {
      val response = configuration.client.`get`("albums/statistics") {
      }
      return when (response.status.value) {
        200 -> AlbumsClient.GetAlbumStatisticsResponseSuccess(response.body<AlbumStatisticsResponseDto>(), response.headers)
        else -> AlbumsClient.GetAlbumStatisticsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.GetAlbumStatisticsResponseUnknownFailure(500)
    }
  }

  override suspend fun getAlbumInfo(
    id: String,
    key: String?,
    slug: String?,
  ): AlbumsClient.GetAlbumInfoResponse {
    try {
      val response = configuration.client.`get`("albums/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        url {
          if (key != null) {
            parameters.append("key", key)
          }
          if (slug != null) {
            parameters.append("slug", slug)
          }
        }
      }
      return when (response.status.value) {
        200 -> AlbumsClient.GetAlbumInfoResponseSuccess(response.body<AlbumResponseDto>(), response.headers)
        else -> AlbumsClient.GetAlbumInfoResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.GetAlbumInfoResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteAlbum(id: String): AlbumsClient.DeleteAlbumResponse {
    try {
      val response = configuration.client.delete("albums/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> AlbumsClient.DeleteAlbumResponseSuccess(response.headers)
        else -> AlbumsClient.DeleteAlbumResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.DeleteAlbumResponseUnknownFailure(500)
    }
  }

  override suspend fun updateAlbumInfo(request: UpdateAlbumDto, id: String): AlbumsClient.UpdateAlbumInfoResponse {
    try {
      val response = configuration.client.patch("albums/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AlbumsClient.UpdateAlbumInfoResponseSuccess(response.body<AlbumResponseDto>(), response.headers)
        else -> AlbumsClient.UpdateAlbumInfoResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.UpdateAlbumInfoResponseUnknownFailure(500)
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

  override suspend fun getAlbumMapMarkers(
    id: String,
    key: String?,
    slug: String?,
  ): AlbumsClient.GetAlbumMapMarkersResponse {
    try {
      val response = configuration.client.`get`("albums/{id}/map-markers".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        url {
          if (key != null) {
            parameters.append("key", key)
          }
          if (slug != null) {
            parameters.append("slug", slug)
          }
        }
      }
      return when (response.status.value) {
        200 -> AlbumsClient.GetAlbumMapMarkersResponseSuccess(response.body<List<MapMarkerResponseDto>>(), response.headers)
        else -> AlbumsClient.GetAlbumMapMarkersResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.GetAlbumMapMarkersResponseUnknownFailure(500)
    }
  }

  override suspend fun updateAlbumUser(
    request: UpdateAlbumUserDto,
    id: String,
    userId: String,
  ): AlbumsClient.UpdateAlbumUserResponse {
    try {
      val response = configuration.client.put("albums/{id}/user/{userId}".replace("/{id}", "/${id.encodeURLPathPart()}").replace("/{userId}", "/${userId.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> AlbumsClient.UpdateAlbumUserResponseSuccess(response.headers)
        else -> AlbumsClient.UpdateAlbumUserResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.UpdateAlbumUserResponseUnknownFailure(500)
    }
  }

  override suspend fun removeUserFromAlbum(id: String, userId: String): AlbumsClient.RemoveUserFromAlbumResponse {
    try {
      val response = configuration.client.delete("albums/{id}/user/{userId}".replace("/{id}", "/${id.encodeURLPathPart()}").replace("/{userId}", "/${userId.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> AlbumsClient.RemoveUserFromAlbumResponseSuccess(response.headers)
        else -> AlbumsClient.RemoveUserFromAlbumResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.RemoveUserFromAlbumResponseUnknownFailure(500)
    }
  }

  override suspend fun addUsersToAlbum(request: AddUsersDto, id: String): AlbumsClient.AddUsersToAlbumResponse {
    try {
      val response = configuration.client.put("albums/{id}/users".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AlbumsClient.AddUsersToAlbumResponseSuccess(response.body<AlbumResponseDto>(), response.headers)
        else -> AlbumsClient.AddUsersToAlbumResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlbumsClient.AddUsersToAlbumResponseUnknownFailure(500)
    }
  }
}
