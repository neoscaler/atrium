package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AdminConfigDto
import app.atrium.`data`.immich.api.model.AssetResponseDto
import app.atrium.`data`.immich.api.model.AssetTypeEnum
import app.atrium.`data`.immich.api.model.AssetVisibility
import app.atrium.`data`.immich.api.model.BulkIdResponseDto
import app.atrium.`data`.immich.api.model.MergePersonDto
import app.atrium.`data`.immich.api.model.QueueCommandDto
import app.atrium.`data`.immich.api.model.QueueName
import app.atrium.`data`.immich.api.model.QueueResponseLegacyDto
import app.atrium.`data`.immich.api.model.QueuesResponseLegacyDto
import app.atrium.`data`.immich.api.model.ServerConfigDto
import app.atrium.`data`.immich.api.model.ServerFeaturesDto
import app.atrium.`data`.immich.api.model.SystemConfigTemplateStorageOptionDto
import app.atrium.`data`.immich.api.model.TemplateDto
import app.atrium.`data`.immich.api.model.TemplateResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface DeprecatedClient {
  /**
   * Render email template
   */
  public suspend fun getNotificationTemplateAdmin(request: TemplateDto, name: String): GetNotificationTemplateAdminResponse

  /**
   * Retrieve queue counts and status
   */
  public suspend fun getQueuesLegacy(): GetQueuesLegacyResponse

  /**
   * Run jobs
   */
  public suspend fun runQueueCommandLegacy(request: QueueCommandDto, name: QueueName): RunQueueCommandLegacyResponse

  /**
   * Merge people
   */
  public suspend fun mergePersonLegacy(request: MergePersonDto, id: String): MergePersonLegacyResponse

  /**
   * Search large assets
   */
  public suspend fun searchLargeAssets(
    albumIds: List<String>? = null,
    city: String? = null,
    country: String? = null,
    createdAfter: String? = null,
    createdBefore: String? = null,
    isEncoded: Boolean? = null,
    isFavorite: Boolean? = null,
    isMotion: Boolean? = null,
    isNotInAlbum: Boolean? = null,
    isOffline: Boolean? = null,
    lensModel: String? = null,
    libraryId: String? = null,
    make: String? = null,
    minFileSize: Long? = null,
    model: String? = null,
    ocr: String? = null,
    personIds: List<String>? = null,
    rating: Long? = null,
    size: Long? = 250,
    state: String? = null,
    tagIds: List<String>? = null,
    takenAfter: String? = null,
    takenBefore: String? = null,
    trashedAfter: String? = null,
    trashedBefore: String? = null,
    type: AssetTypeEnum? = null,
    updatedAfter: String? = null,
    updatedBefore: String? = null,
    visibility: AssetVisibility? = null,
    withDeleted: Boolean? = null,
    withExif: Boolean? = null,
  ): SearchLargeAssetsResponse

  /**
   * Get config
   */
  public suspend fun getServerConfig(): GetServerConfigResponse

  /**
   * Get features
   */
  public suspend fun getServerFeatures(): GetServerFeaturesResponse

  /**
   * Get system configuration
   */
  public suspend fun getConfig(): GetConfigResponse

  /**
   * Update system configuration
   */
  public suspend fun updateConfig(request: AdminConfigDto): UpdateConfigResponse

  /**
   * Get system configuration defaults
   */
  public suspend fun getConfigDefaults(): GetConfigDefaultsResponse

  /**
   * Get storage template options
   */
  public suspend fun getStorageTemplateOptions(): GetStorageTemplateOptionsResponse

  @Serializable
  public sealed class GetNotificationTemplateAdminResponse : OperationResponse<TemplateResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNotificationTemplateAdminResponseSuccess(
    override val body: TemplateResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationTemplateAdminResponse(),
      OperationResponseSuccess<TemplateResponseDto>

  @Serializable
  public data class GetNotificationTemplateAdminResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationTemplateAdminResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetQueuesLegacyResponse : OperationResponse<QueuesResponseLegacyDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetQueuesLegacyResponseSuccess(
    override val body: QueuesResponseLegacyDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetQueuesLegacyResponse(),
      OperationResponseSuccess<QueuesResponseLegacyDto>

  @Serializable
  public data class GetQueuesLegacyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetQueuesLegacyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RunQueueCommandLegacyResponse : OperationResponse<QueueResponseLegacyDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RunQueueCommandLegacyResponseSuccess(
    override val body: QueueResponseLegacyDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RunQueueCommandLegacyResponse(),
      OperationResponseSuccess<QueueResponseLegacyDto>

  @Serializable
  public data class RunQueueCommandLegacyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RunQueueCommandLegacyResponse(),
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
  public sealed class SearchLargeAssetsResponse : OperationResponse<List<AssetResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchLargeAssetsResponseSuccess(
    override val body: List<AssetResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchLargeAssetsResponse(),
      OperationResponseSuccess<List<AssetResponseDto>>

  @Serializable
  public data class SearchLargeAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchLargeAssetsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetServerConfigResponse : OperationResponse<ServerConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetServerConfigResponseSuccess(
    override val body: ServerConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerConfigResponse(),
      OperationResponseSuccess<ServerConfigDto>

  @Serializable
  public data class GetServerConfigResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerConfigResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetServerFeaturesResponse : OperationResponse<ServerFeaturesDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetServerFeaturesResponseSuccess(
    override val body: ServerFeaturesDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerFeaturesResponse(),
      OperationResponseSuccess<ServerFeaturesDto>

  @Serializable
  public data class GetServerFeaturesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetServerFeaturesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetConfigResponse : OperationResponse<AdminConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetConfigResponseSuccess(
    override val body: AdminConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConfigResponse(),
      OperationResponseSuccess<AdminConfigDto>

  @Serializable
  public data class GetConfigResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConfigResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateConfigResponse : OperationResponse<AdminConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateConfigResponseSuccess(
    override val body: AdminConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateConfigResponse(),
      OperationResponseSuccess<AdminConfigDto>

  @Serializable
  public data class UpdateConfigResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateConfigResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetConfigDefaultsResponse : OperationResponse<AdminConfigDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetConfigDefaultsResponseSuccess(
    override val body: AdminConfigDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConfigDefaultsResponse(),
      OperationResponseSuccess<AdminConfigDto>

  @Serializable
  public data class GetConfigDefaultsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConfigDefaultsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetStorageTemplateOptionsResponse : OperationResponse<SystemConfigTemplateStorageOptionDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetStorageTemplateOptionsResponseSuccess(
    override val body: SystemConfigTemplateStorageOptionDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStorageTemplateOptionsResponse(),
      OperationResponseSuccess<SystemConfigTemplateStorageOptionDto>

  @Serializable
  public data class GetStorageTemplateOptionsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStorageTemplateOptionsResponse(),
      OperationResponseUnknownFailure
}

public fun DeprecatedClient(configuration: ClientConfiguration = defaultClientConfiguration): DeprecatedClient = DefaultDeprecatedClient(configuration)

public class DefaultDeprecatedClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : DeprecatedClient {
  override suspend fun getNotificationTemplateAdmin(request: TemplateDto, name: String): DeprecatedClient.GetNotificationTemplateAdminResponse {
    try {
      val response = configuration.client.post("admin/notifications/templates/{name}".replace("/{name}", "/${name.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> DeprecatedClient.GetNotificationTemplateAdminResponseSuccess(response.body<TemplateResponseDto>(), response.headers)
        else -> DeprecatedClient.GetNotificationTemplateAdminResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DeprecatedClient.GetNotificationTemplateAdminResponseUnknownFailure(500)
    }
  }

  override suspend fun getQueuesLegacy(): DeprecatedClient.GetQueuesLegacyResponse {
    try {
      val response = configuration.client.`get`("jobs") {
      }
      return when (response.status.value) {
        200 -> DeprecatedClient.GetQueuesLegacyResponseSuccess(response.body<QueuesResponseLegacyDto>(), response.headers)
        else -> DeprecatedClient.GetQueuesLegacyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DeprecatedClient.GetQueuesLegacyResponseUnknownFailure(500)
    }
  }

  override suspend fun runQueueCommandLegacy(request: QueueCommandDto, name: QueueName): DeprecatedClient.RunQueueCommandLegacyResponse {
    try {
      val response = configuration.client.put("jobs/{name}".replace("/{name}", "/${name.serialName().encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> DeprecatedClient.RunQueueCommandLegacyResponseSuccess(response.body<QueueResponseLegacyDto>(), response.headers)
        else -> DeprecatedClient.RunQueueCommandLegacyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DeprecatedClient.RunQueueCommandLegacyResponseUnknownFailure(500)
    }
  }

  override suspend fun mergePersonLegacy(request: MergePersonDto, id: String): DeprecatedClient.MergePersonLegacyResponse {
    try {
      val response = configuration.client.post("people/{id}/merge".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> DeprecatedClient.MergePersonLegacyResponseSuccess(response.body<List<BulkIdResponseDto>>(), response.headers)
        else -> DeprecatedClient.MergePersonLegacyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DeprecatedClient.MergePersonLegacyResponseUnknownFailure(500)
    }
  }

  override suspend fun searchLargeAssets(
    albumIds: List<String>?,
    city: String?,
    country: String?,
    createdAfter: String?,
    createdBefore: String?,
    isEncoded: Boolean?,
    isFavorite: Boolean?,
    isMotion: Boolean?,
    isNotInAlbum: Boolean?,
    isOffline: Boolean?,
    lensModel: String?,
    libraryId: String?,
    make: String?,
    minFileSize: Long?,
    model: String?,
    ocr: String?,
    personIds: List<String>?,
    rating: Long?,
    size: Long?,
    state: String?,
    tagIds: List<String>?,
    takenAfter: String?,
    takenBefore: String?,
    trashedAfter: String?,
    trashedBefore: String?,
    type: AssetTypeEnum?,
    updatedAfter: String?,
    updatedBefore: String?,
    visibility: AssetVisibility?,
    withDeleted: Boolean?,
    withExif: Boolean?,
  ): DeprecatedClient.SearchLargeAssetsResponse {
    try {
      val response = configuration.client.post("search/large-assets") {
        url {
          if (albumIds != null) {
            parameters.appendAll("albumIds", albumIds)
          }
          if (city != null) {
            parameters.append("city", city)
          }
          if (country != null) {
            parameters.append("country", country)
          }
          if (createdAfter != null) {
            parameters.append("createdAfter", createdAfter)
          }
          if (createdBefore != null) {
            parameters.append("createdBefore", createdBefore)
          }
          if (isEncoded != null) {
            parameters.append("isEncoded", isEncoded.toString())
          }
          if (isFavorite != null) {
            parameters.append("isFavorite", isFavorite.toString())
          }
          if (isMotion != null) {
            parameters.append("isMotion", isMotion.toString())
          }
          if (isNotInAlbum != null) {
            parameters.append("isNotInAlbum", isNotInAlbum.toString())
          }
          if (isOffline != null) {
            parameters.append("isOffline", isOffline.toString())
          }
          if (lensModel != null) {
            parameters.append("lensModel", lensModel)
          }
          if (libraryId != null) {
            parameters.append("libraryId", libraryId)
          }
          if (make != null) {
            parameters.append("make", make)
          }
          if (minFileSize != null) {
            parameters.append("minFileSize", minFileSize.toString())
          }
          if (model != null) {
            parameters.append("model", model)
          }
          if (ocr != null) {
            parameters.append("ocr", ocr)
          }
          if (personIds != null) {
            parameters.appendAll("personIds", personIds)
          }
          if (rating != null) {
            parameters.append("rating", rating.toString())
          }
          if (size != null) {
            parameters.append("size", size.toString())
          }
          if (state != null) {
            parameters.append("state", state)
          }
          if (tagIds != null) {
            parameters.appendAll("tagIds", tagIds)
          }
          if (takenAfter != null) {
            parameters.append("takenAfter", takenAfter)
          }
          if (takenBefore != null) {
            parameters.append("takenBefore", takenBefore)
          }
          if (trashedAfter != null) {
            parameters.append("trashedAfter", trashedAfter)
          }
          if (trashedBefore != null) {
            parameters.append("trashedBefore", trashedBefore)
          }
          if (type != null) {
            parameters.append("type", type.serialName())
          }
          if (updatedAfter != null) {
            parameters.append("updatedAfter", updatedAfter)
          }
          if (updatedBefore != null) {
            parameters.append("updatedBefore", updatedBefore)
          }
          if (visibility != null) {
            parameters.append("visibility", visibility.serialName())
          }
          if (withDeleted != null) {
            parameters.append("withDeleted", withDeleted.toString())
          }
          if (withExif != null) {
            parameters.append("withExif", withExif.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> DeprecatedClient.SearchLargeAssetsResponseSuccess(response.body<List<AssetResponseDto>>(), response.headers)
        else -> DeprecatedClient.SearchLargeAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DeprecatedClient.SearchLargeAssetsResponseUnknownFailure(500)
    }
  }

  override suspend fun getServerConfig(): DeprecatedClient.GetServerConfigResponse {
    try {
      val response = configuration.client.`get`("server/config") {
      }
      return when (response.status.value) {
        200 -> DeprecatedClient.GetServerConfigResponseSuccess(response.body<ServerConfigDto>(), response.headers)
        else -> DeprecatedClient.GetServerConfigResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DeprecatedClient.GetServerConfigResponseUnknownFailure(500)
    }
  }

  override suspend fun getServerFeatures(): DeprecatedClient.GetServerFeaturesResponse {
    try {
      val response = configuration.client.`get`("server/features") {
      }
      return when (response.status.value) {
        200 -> DeprecatedClient.GetServerFeaturesResponseSuccess(response.body<ServerFeaturesDto>(), response.headers)
        else -> DeprecatedClient.GetServerFeaturesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DeprecatedClient.GetServerFeaturesResponseUnknownFailure(500)
    }
  }

  override suspend fun getConfig(): DeprecatedClient.GetConfigResponse {
    try {
      val response = configuration.client.`get`("system-config") {
      }
      return when (response.status.value) {
        200 -> DeprecatedClient.GetConfigResponseSuccess(response.body<AdminConfigDto>(), response.headers)
        else -> DeprecatedClient.GetConfigResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DeprecatedClient.GetConfigResponseUnknownFailure(500)
    }
  }

  override suspend fun updateConfig(request: AdminConfigDto): DeprecatedClient.UpdateConfigResponse {
    try {
      val response = configuration.client.put("system-config") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> DeprecatedClient.UpdateConfigResponseSuccess(response.body<AdminConfigDto>(), response.headers)
        else -> DeprecatedClient.UpdateConfigResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DeprecatedClient.UpdateConfigResponseUnknownFailure(500)
    }
  }

  override suspend fun getConfigDefaults(): DeprecatedClient.GetConfigDefaultsResponse {
    try {
      val response = configuration.client.`get`("system-config/defaults") {
      }
      return when (response.status.value) {
        200 -> DeprecatedClient.GetConfigDefaultsResponseSuccess(response.body<AdminConfigDto>(), response.headers)
        else -> DeprecatedClient.GetConfigDefaultsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DeprecatedClient.GetConfigDefaultsResponseUnknownFailure(500)
    }
  }

  override suspend fun getStorageTemplateOptions(): DeprecatedClient.GetStorageTemplateOptionsResponse {
    try {
      val response = configuration.client.`get`("system-config/storage-template-options") {
      }
      return when (response.status.value) {
        200 -> DeprecatedClient.GetStorageTemplateOptionsResponseSuccess(response.body<SystemConfigTemplateStorageOptionDto>(), response.headers)
        else -> DeprecatedClient.GetStorageTemplateOptionsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DeprecatedClient.GetStorageTemplateOptionsResponseUnknownFailure(500)
    }
  }
}
