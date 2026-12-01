package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.BulkIdResponseDto
import app.atrium.`data`.immich.api.model.BulkIdsDto
import app.atrium.`data`.immich.api.model.TagBulkAssetsDto
import app.atrium.`data`.immich.api.model.TagBulkAssetsResponseDto
import app.atrium.`data`.immich.api.model.TagCreateDto
import app.atrium.`data`.immich.api.model.TagResponseDto
import app.atrium.`data`.immich.api.model.TagUpdateDto
import app.atrium.`data`.immich.api.model.TagUpsertDto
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

public interface TagsClient {
  /**
   * Retrieve tags
   */
  public suspend fun getAllTags(): GetAllTagsResponse

  /**
   * Upsert tags
   */
  public suspend fun upsertTags(request: TagUpsertDto): UpsertTagsResponse

  /**
   * Create a tag
   */
  public suspend fun createTag(request: TagCreateDto): CreateTagResponse

  /**
   * Tag assets
   */
  public suspend fun bulkTagAssets(request: TagBulkAssetsDto): BulkTagAssetsResponse

  /**
   * Retrieve a tag
   */
  public suspend fun getTagById(id: String): GetTagByIdResponse

  /**
   * Update a tag
   */
  public suspend fun updateTag(request: TagUpdateDto, id: String): UpdateTagResponse

  /**
   * Delete a tag
   */
  public suspend fun deleteTag(id: String): DeleteTagResponse

  /**
   * Tag assets
   */
  public suspend fun tagAssets(request: BulkIdsDto, id: String): TagAssetsResponse

  /**
   * Untag assets
   */
  public suspend fun untagAssets(request: BulkIdsDto, id: String): UntagAssetsResponse

  @Serializable
  public sealed class GetAllTagsResponse : OperationResponse<List<TagResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAllTagsResponseSuccess(
    override val body: List<TagResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAllTagsResponse(),
      OperationResponseSuccess<List<TagResponseDto>>

  @Serializable
  public data class GetAllTagsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAllTagsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpsertTagsResponse : OperationResponse<List<TagResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpsertTagsResponseSuccess(
    override val body: List<TagResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpsertTagsResponse(),
      OperationResponseSuccess<List<TagResponseDto>>

  @Serializable
  public data class UpsertTagsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpsertTagsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateTagResponse : OperationResponse<TagResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateTagResponseSuccess(
    override val body: TagResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateTagResponse(),
      OperationResponseSuccess<TagResponseDto>

  @Serializable
  public data class CreateTagResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateTagResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class BulkTagAssetsResponse : OperationResponse<TagBulkAssetsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class BulkTagAssetsResponseSuccess(
    override val body: TagBulkAssetsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : BulkTagAssetsResponse(),
      OperationResponseSuccess<TagBulkAssetsResponseDto>

  @Serializable
  public data class BulkTagAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : BulkTagAssetsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetTagByIdResponse : OperationResponse<TagResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTagByIdResponseSuccess(
    override val body: TagResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTagByIdResponse(),
      OperationResponseSuccess<TagResponseDto>

  @Serializable
  public data class GetTagByIdResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTagByIdResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateTagResponse : OperationResponse<TagResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateTagResponseSuccess(
    override val body: TagResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateTagResponse(),
      OperationResponseSuccess<TagResponseDto>

  @Serializable
  public data class UpdateTagResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateTagResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteTagResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteTagResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteTagResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteTagResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteTagResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class TagAssetsResponse : OperationResponse<List<BulkIdResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class TagAssetsResponseSuccess(
    override val body: List<BulkIdResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : TagAssetsResponse(),
      OperationResponseSuccess<List<BulkIdResponseDto>>

  @Serializable
  public data class TagAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : TagAssetsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UntagAssetsResponse : OperationResponse<List<BulkIdResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UntagAssetsResponseSuccess(
    override val body: List<BulkIdResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UntagAssetsResponse(),
      OperationResponseSuccess<List<BulkIdResponseDto>>

  @Serializable
  public data class UntagAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UntagAssetsResponse(),
      OperationResponseUnknownFailure
}

public fun TagsClient(configuration: ClientConfiguration = defaultClientConfiguration): TagsClient = DefaultTagsClient(configuration)

public class DefaultTagsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : TagsClient {
  override suspend fun getAllTags(): TagsClient.GetAllTagsResponse {
    try {
      val response = configuration.client.`get`("tags") {
      }
      return when (response.status.value) {
        200 -> TagsClient.GetAllTagsResponseSuccess(response.body<List<TagResponseDto>>(), response.headers)
        else -> TagsClient.GetAllTagsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TagsClient.GetAllTagsResponseUnknownFailure(500)
    }
  }

  override suspend fun upsertTags(request: TagUpsertDto): TagsClient.UpsertTagsResponse {
    try {
      val response = configuration.client.put("tags") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> TagsClient.UpsertTagsResponseSuccess(response.body<List<TagResponseDto>>(), response.headers)
        else -> TagsClient.UpsertTagsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TagsClient.UpsertTagsResponseUnknownFailure(500)
    }
  }

  override suspend fun createTag(request: TagCreateDto): TagsClient.CreateTagResponse {
    try {
      val response = configuration.client.post("tags") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> TagsClient.CreateTagResponseSuccess(response.body<TagResponseDto>(), response.headers)
        else -> TagsClient.CreateTagResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TagsClient.CreateTagResponseUnknownFailure(500)
    }
  }

  override suspend fun bulkTagAssets(request: TagBulkAssetsDto): TagsClient.BulkTagAssetsResponse {
    try {
      val response = configuration.client.put("tags/assets") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> TagsClient.BulkTagAssetsResponseSuccess(response.body<TagBulkAssetsResponseDto>(), response.headers)
        else -> TagsClient.BulkTagAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TagsClient.BulkTagAssetsResponseUnknownFailure(500)
    }
  }

  override suspend fun getTagById(id: String): TagsClient.GetTagByIdResponse {
    try {
      val response = configuration.client.`get`("tags/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> TagsClient.GetTagByIdResponseSuccess(response.body<TagResponseDto>(), response.headers)
        else -> TagsClient.GetTagByIdResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TagsClient.GetTagByIdResponseUnknownFailure(500)
    }
  }

  override suspend fun updateTag(request: TagUpdateDto, id: String): TagsClient.UpdateTagResponse {
    try {
      val response = configuration.client.put("tags/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> TagsClient.UpdateTagResponseSuccess(response.body<TagResponseDto>(), response.headers)
        else -> TagsClient.UpdateTagResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TagsClient.UpdateTagResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteTag(id: String): TagsClient.DeleteTagResponse {
    try {
      val response = configuration.client.delete("tags/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> TagsClient.DeleteTagResponseSuccess(response.headers)
        else -> TagsClient.DeleteTagResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TagsClient.DeleteTagResponseUnknownFailure(500)
    }
  }

  override suspend fun tagAssets(request: BulkIdsDto, id: String): TagsClient.TagAssetsResponse {
    try {
      val response = configuration.client.put("tags/{id}/assets".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> TagsClient.TagAssetsResponseSuccess(response.body<List<BulkIdResponseDto>>(), response.headers)
        else -> TagsClient.TagAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TagsClient.TagAssetsResponseUnknownFailure(500)
    }
  }

  override suspend fun untagAssets(request: BulkIdsDto, id: String): TagsClient.UntagAssetsResponse {
    try {
      val response = configuration.client.delete("tags/{id}/assets".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> TagsClient.UntagAssetsResponseSuccess(response.body<List<BulkIdResponseDto>>(), response.headers)
        else -> TagsClient.UntagAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TagsClient.UntagAssetsResponseUnknownFailure(500)
    }
  }
}
