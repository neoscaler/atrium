package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetIdsDto
import app.atrium.`data`.immich.api.model.AssetIdsResponseDto
import app.atrium.`data`.immich.api.model.SharedLinkCreateDto
import app.atrium.`data`.immich.api.model.SharedLinkEditDto
import app.atrium.`data`.immich.api.model.SharedLinkLoginDto
import app.atrium.`data`.immich.api.model.SharedLinkResponseDto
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
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface SharedLinksClient {
  /**
   * Retrieve all shared links
   */
  public suspend fun getAllSharedLinks(albumId: String? = null, id: String? = null): GetAllSharedLinksResponse

  /**
   * Create a shared link
   */
  public suspend fun createSharedLink(request: SharedLinkCreateDto): CreateSharedLinkResponse

  /**
   * Shared link login
   */
  public suspend fun sharedLinkLogin(
    request: SharedLinkLoginDto,
    key: String? = null,
    slug: String? = null,
  ): SharedLinkLoginResponse

  /**
   * Retrieve current shared link
   */
  public suspend fun getMySharedLink(key: String? = null, slug: String? = null): GetMySharedLinkResponse

  /**
   * Retrieve a shared link
   */
  public suspend fun getSharedLinkById(id: String): GetSharedLinkByIdResponse

  /**
   * Delete a shared link
   */
  public suspend fun removeSharedLink(id: String): RemoveSharedLinkResponse

  /**
   * Update a shared link
   */
  public suspend fun updateSharedLink(request: SharedLinkEditDto, id: String): UpdateSharedLinkResponse

  /**
   * Add assets to a shared link
   */
  public suspend fun addSharedLinkAssets(request: AssetIdsDto, id: String): AddSharedLinkAssetsResponse

  /**
   * Remove assets from a shared link
   */
  public suspend fun removeSharedLinkAssets(request: AssetIdsDto, id: String): RemoveSharedLinkAssetsResponse

  @Serializable
  public sealed class GetAllSharedLinksResponse : OperationResponse<List<SharedLinkResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAllSharedLinksResponseSuccess(
    override val body: List<SharedLinkResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAllSharedLinksResponse(),
      OperationResponseSuccess<List<SharedLinkResponseDto>>

  @Serializable
  public data class GetAllSharedLinksResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAllSharedLinksResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateSharedLinkResponse : OperationResponse<SharedLinkResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateSharedLinkResponseSuccess(
    override val body: SharedLinkResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateSharedLinkResponse(),
      OperationResponseSuccess<SharedLinkResponseDto>

  @Serializable
  public data class CreateSharedLinkResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateSharedLinkResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SharedLinkLoginResponse : OperationResponse<SharedLinkResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SharedLinkLoginResponseSuccess(
    override val body: SharedLinkResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SharedLinkLoginResponse(),
      OperationResponseSuccess<SharedLinkResponseDto>

  @Serializable
  public data class SharedLinkLoginResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SharedLinkLoginResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMySharedLinkResponse : OperationResponse<SharedLinkResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMySharedLinkResponseSuccess(
    override val body: SharedLinkResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMySharedLinkResponse(),
      OperationResponseSuccess<SharedLinkResponseDto>

  @Serializable
  public data class GetMySharedLinkResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMySharedLinkResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetSharedLinkByIdResponse : OperationResponse<SharedLinkResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSharedLinkByIdResponseSuccess(
    override val body: SharedLinkResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSharedLinkByIdResponse(),
      OperationResponseSuccess<SharedLinkResponseDto>

  @Serializable
  public data class GetSharedLinkByIdResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSharedLinkByIdResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RemoveSharedLinkResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RemoveSharedLinkResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveSharedLinkResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class RemoveSharedLinkResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveSharedLinkResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateSharedLinkResponse : OperationResponse<SharedLinkResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateSharedLinkResponseSuccess(
    override val body: SharedLinkResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateSharedLinkResponse(),
      OperationResponseSuccess<SharedLinkResponseDto>

  @Serializable
  public data class UpdateSharedLinkResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateSharedLinkResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class AddSharedLinkAssetsResponse : OperationResponse<List<AssetIdsResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AddSharedLinkAssetsResponseSuccess(
    override val body: List<AssetIdsResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AddSharedLinkAssetsResponse(),
      OperationResponseSuccess<List<AssetIdsResponseDto>>

  @Serializable
  public data class AddSharedLinkAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AddSharedLinkAssetsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RemoveSharedLinkAssetsResponse : OperationResponse<List<AssetIdsResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RemoveSharedLinkAssetsResponseSuccess(
    override val body: List<AssetIdsResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveSharedLinkAssetsResponse(),
      OperationResponseSuccess<List<AssetIdsResponseDto>>

  @Serializable
  public data class RemoveSharedLinkAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveSharedLinkAssetsResponse(),
      OperationResponseUnknownFailure
}

public fun SharedLinksClient(configuration: ClientConfiguration = defaultClientConfiguration): SharedLinksClient = DefaultSharedLinksClient(configuration)

public class DefaultSharedLinksClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : SharedLinksClient {
  override suspend fun getAllSharedLinks(albumId: String?, id: String?): SharedLinksClient.GetAllSharedLinksResponse {
    try {
      val response = configuration.client.`get`("shared-links") {
        url {
          if (albumId != null) {
            parameters.append("albumId", albumId)
          }
          if (id != null) {
            parameters.append("id", id)
          }
        }
      }
      return when (response.status.value) {
        200 -> SharedLinksClient.GetAllSharedLinksResponseSuccess(response.body<List<SharedLinkResponseDto>>(), response.headers)
        else -> SharedLinksClient.GetAllSharedLinksResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SharedLinksClient.GetAllSharedLinksResponseUnknownFailure(500)
    }
  }

  override suspend fun createSharedLink(request: SharedLinkCreateDto): SharedLinksClient.CreateSharedLinkResponse {
    try {
      val response = configuration.client.post("shared-links") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> SharedLinksClient.CreateSharedLinkResponseSuccess(response.body<SharedLinkResponseDto>(), response.headers)
        else -> SharedLinksClient.CreateSharedLinkResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SharedLinksClient.CreateSharedLinkResponseUnknownFailure(500)
    }
  }

  override suspend fun sharedLinkLogin(
    request: SharedLinkLoginDto,
    key: String?,
    slug: String?,
  ): SharedLinksClient.SharedLinkLoginResponse {
    try {
      val response = configuration.client.post("shared-links/login") {
        url {
          if (key != null) {
            parameters.append("key", key)
          }
          if (slug != null) {
            parameters.append("slug", slug)
          }
        }
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> SharedLinksClient.SharedLinkLoginResponseSuccess(response.body<SharedLinkResponseDto>(), response.headers)
        else -> SharedLinksClient.SharedLinkLoginResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SharedLinksClient.SharedLinkLoginResponseUnknownFailure(500)
    }
  }

  override suspend fun getMySharedLink(key: String?, slug: String?): SharedLinksClient.GetMySharedLinkResponse {
    try {
      val response = configuration.client.`get`("shared-links/me") {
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
        200 -> SharedLinksClient.GetMySharedLinkResponseSuccess(response.body<SharedLinkResponseDto>(), response.headers)
        else -> SharedLinksClient.GetMySharedLinkResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SharedLinksClient.GetMySharedLinkResponseUnknownFailure(500)
    }
  }

  override suspend fun getSharedLinkById(id: String): SharedLinksClient.GetSharedLinkByIdResponse {
    try {
      val response = configuration.client.`get`("shared-links/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> SharedLinksClient.GetSharedLinkByIdResponseSuccess(response.body<SharedLinkResponseDto>(), response.headers)
        else -> SharedLinksClient.GetSharedLinkByIdResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SharedLinksClient.GetSharedLinkByIdResponseUnknownFailure(500)
    }
  }

  override suspend fun removeSharedLink(id: String): SharedLinksClient.RemoveSharedLinkResponse {
    try {
      val response = configuration.client.delete("shared-links/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> SharedLinksClient.RemoveSharedLinkResponseSuccess(response.headers)
        else -> SharedLinksClient.RemoveSharedLinkResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SharedLinksClient.RemoveSharedLinkResponseUnknownFailure(500)
    }
  }

  override suspend fun updateSharedLink(request: SharedLinkEditDto, id: String): SharedLinksClient.UpdateSharedLinkResponse {
    try {
      val response = configuration.client.patch("shared-links/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> SharedLinksClient.UpdateSharedLinkResponseSuccess(response.body<SharedLinkResponseDto>(), response.headers)
        else -> SharedLinksClient.UpdateSharedLinkResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SharedLinksClient.UpdateSharedLinkResponseUnknownFailure(500)
    }
  }

  override suspend fun addSharedLinkAssets(request: AssetIdsDto, id: String): SharedLinksClient.AddSharedLinkAssetsResponse {
    try {
      val response = configuration.client.put("shared-links/{id}/assets".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> SharedLinksClient.AddSharedLinkAssetsResponseSuccess(response.body<List<AssetIdsResponseDto>>(), response.headers)
        else -> SharedLinksClient.AddSharedLinkAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SharedLinksClient.AddSharedLinkAssetsResponseUnknownFailure(500)
    }
  }

  override suspend fun removeSharedLinkAssets(request: AssetIdsDto, id: String): SharedLinksClient.RemoveSharedLinkAssetsResponse {
    try {
      val response = configuration.client.delete("shared-links/{id}/assets".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> SharedLinksClient.RemoveSharedLinkAssetsResponseSuccess(response.body<List<AssetIdsResponseDto>>(), response.headers)
        else -> SharedLinksClient.RemoveSharedLinkAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SharedLinksClient.RemoveSharedLinkAssetsResponseUnknownFailure(500)
    }
  }
}
