package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.TagCreateDto
import app.atrium.`data`.immich.api.model.TagResponseDto
import app.atrium.`data`.immich.api.model.TagUpsertDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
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
}
