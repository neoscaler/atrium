package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetBulkDeleteDto
import app.atrium.`data`.immich.api.model.AssetBulkUpdateDto
import app.atrium.`data`.immich.api.model.AssetBulkUploadCheckDto
import app.atrium.`data`.immich.api.model.AssetBulkUploadCheckResponseDto
import app.atrium.`data`.immich.api.model.AssetCopyDto
import app.atrium.`data`.immich.api.model.AssetEditsCreateDto
import app.atrium.`data`.immich.api.model.AssetEditsResponseDto
import app.atrium.`data`.immich.api.model.AssetJobsDto
import app.atrium.`data`.immich.api.model.AssetMediaResponseDto
import app.atrium.`data`.immich.api.model.AssetMediaSize
import app.atrium.`data`.immich.api.model.AssetMetadataBulkDeleteDto
import app.atrium.`data`.immich.api.model.AssetMetadataBulkResponseDto
import app.atrium.`data`.immich.api.model.AssetMetadataBulkUpsertDto
import app.atrium.`data`.immich.api.model.AssetMetadataResponseDto
import app.atrium.`data`.immich.api.model.AssetMetadataUpsertDto
import app.atrium.`data`.immich.api.model.AssetMetadataUpsertItemDto
import app.atrium.`data`.immich.api.model.AssetOcrResponseDto
import app.atrium.`data`.immich.api.model.AssetResponseDto
import app.atrium.`data`.immich.api.model.AssetStatsResponseDto
import app.atrium.`data`.immich.api.model.AssetVisibility
import app.atrium.`data`.immich.api.model.UpdateAssetDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.delete
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Boolean
import kotlin.ByteArray
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import io.ktor.client.request.`header` as setHeader

public interface AssetsClient {
  /**
   * Update assets
   */
  public suspend fun updateAssets(request: AssetBulkUpdateDto): UpdateAssetsResponse

  /**
   * Upload asset
   */
  public suspend fun uploadAsset(
    form: UploadAssetForm,
    key: String? = null,
    slug: String? = null,
    xImmichChecksum: String? = null,
  ): UploadAssetResponse

  /**
   * Delete assets
   */
  public suspend fun deleteAssets(request: AssetBulkDeleteDto): DeleteAssetsResponse

  /**
   * Check bulk upload
   */
  public suspend fun checkBulkUpload(request: AssetBulkUploadCheckDto): CheckBulkUploadResponse

  /**
   * Copy asset
   */
  public suspend fun copyAsset(request: AssetCopyDto): CopyAssetResponse

  /**
   * Run an asset job
   */
  public suspend fun runAssetJobs(request: AssetJobsDto): RunAssetJobsResponse

  /**
   * Upsert asset metadata
   */
  public suspend fun updateBulkAssetMetadata(request: AssetMetadataBulkUpsertDto): UpdateBulkAssetMetadataResponse

  /**
   * Delete asset metadata
   */
  public suspend fun deleteBulkAssetMetadata(request: AssetMetadataBulkDeleteDto): DeleteBulkAssetMetadataResponse

  /**
   * Get asset statistics
   */
  public suspend fun getAssetStatistics(
    isFavorite: Boolean? = null,
    isTrashed: Boolean? = null,
    visibility: AssetVisibility? = null,
  ): GetAssetStatisticsResponse

  /**
   * Retrieve an asset
   */
  public suspend fun getAssetInfo(
    id: String,
    key: String? = null,
    slug: String? = null,
  ): GetAssetInfoResponse

  /**
   * Update an asset
   */
  public suspend fun updateAsset(request: UpdateAssetDto, id: String): UpdateAssetResponse

  /**
   * Retrieve edits for an existing asset
   */
  public suspend fun getAssetEdits(id: String): GetAssetEditsResponse

  /**
   * Apply edits to an existing asset
   */
  public suspend fun editAsset(request: AssetEditsCreateDto, id: String): EditAssetResponse

  /**
   * Remove edits from an existing asset
   */
  public suspend fun removeAssetEdits(id: String): RemoveAssetEditsResponse

  /**
   * Get asset metadata
   */
  public suspend fun getAssetMetadata(id: String): GetAssetMetadataResponse

  /**
   * Update asset metadata
   */
  public suspend fun updateAssetMetadata(request: AssetMetadataUpsertDto, id: String): UpdateAssetMetadataResponse

  /**
   * Retrieve asset metadata by key
   */
  public suspend fun getAssetMetadataByKey(id: String, key: String): GetAssetMetadataByKeyResponse

  /**
   * Delete asset metadata by key
   */
  public suspend fun deleteAssetMetadata(id: String, key: String): DeleteAssetMetadataResponse

  /**
   * Retrieve asset OCR data
   */
  public suspend fun getAssetOcr(id: String): GetAssetOcrResponse

  /**
   * Download original asset
   */
  public suspend fun downloadAsset(
    id: String,
    edited: Boolean? = null,
    key: String? = null,
    slug: String? = null,
  ): DownloadAssetResponse

  /**
   * View asset thumbnail
   */
  public suspend fun viewAsset(
    id: String,
    edited: Boolean? = null,
    key: String? = null,
    size: AssetMediaSize? = null,
    slug: String? = null,
  ): ViewAssetResponse

  /**
   * Play asset video
   */
  public suspend fun playAssetVideo(
    id: String,
    key: String? = null,
    slug: String? = null,
  ): PlayAssetVideoResponse

  /**
   * Get HLS main playlist
   */
  public suspend fun getMainPlaylist(
    id: String,
    key: String? = null,
    slug: String? = null,
  ): GetMainPlaylistResponse

  /**
   * End HLS streaming session
   */
  public suspend fun endSession(
    id: String,
    sessionId: String,
    key: String? = null,
    slug: String? = null,
  ): EndSessionResponse

  /**
   * Get HLS media playlist
   */
  public suspend fun getMediaPlaylist(
    id: String,
    sessionId: String,
    variantIndex: Long,
    key: String? = null,
    slug: String? = null,
    xImmichHlsPos: Double? = null,
  ): GetMediaPlaylistResponse

  /**
   * Get HLS segment or init file
   */
  public suspend fun getSegment(
    filename: String,
    id: String,
    sessionId: String,
    variantIndex: Long,
    key: String? = null,
    slug: String? = null,
    xImmichHlsMsn: Long? = null,
  ): GetSegmentResponse

  @Serializable
  public sealed class UpdateAssetsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateAssetsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAssetsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAssetsResponse(),
      OperationResponseUnknownFailure

  public data class UploadAssetForm(
    public val assetData: UploadAssetFormFile,
    public val duration: Long? = null,
    public val fileCreatedAt: String,
    public val fileModifiedAt: String,
    public val filename: String? = null,
    public val isFavorite: Boolean? = null,
    public val livePhotoVideoId: String? = null,
    public val metadata: List<AssetMetadataUpsertItemDto>? = null,
    public val sidecarData: UploadAssetFormFile? = null,
    public val visibility: AssetVisibility? = null,
  )

  public data class UploadAssetFormFile(
    public val bytes: ByteArray,
    public val contentType: ContentType,
    public val filename: String = "upload",
  )

  @Serializable
  public sealed class UploadAssetResponse : OperationResponse<AssetMediaResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UploadAssetResponseSuccess(
    override val body: AssetMediaResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadAssetResponse(),
      OperationResponseSuccess<AssetMediaResponseDto>

  @Serializable
  public data class UploadAssetResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadAssetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteAssetsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteAssetsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAssetsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteAssetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAssetsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CheckBulkUploadResponse : OperationResponse<AssetBulkUploadCheckResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CheckBulkUploadResponseSuccess(
    override val body: AssetBulkUploadCheckResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CheckBulkUploadResponse(),
      OperationResponseSuccess<AssetBulkUploadCheckResponseDto>

  @Serializable
  public data class CheckBulkUploadResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CheckBulkUploadResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CopyAssetResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CopyAssetResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CopyAssetResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CopyAssetResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CopyAssetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RunAssetJobsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RunAssetJobsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RunAssetJobsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class RunAssetJobsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RunAssetJobsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateBulkAssetMetadataResponse : OperationResponse<List<AssetMetadataBulkResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateBulkAssetMetadataResponseSuccess(
    override val body: List<AssetMetadataBulkResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateBulkAssetMetadataResponse(),
      OperationResponseSuccess<List<AssetMetadataBulkResponseDto>>

  @Serializable
  public data class UpdateBulkAssetMetadataResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateBulkAssetMetadataResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteBulkAssetMetadataResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteBulkAssetMetadataResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteBulkAssetMetadataResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteBulkAssetMetadataResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteBulkAssetMetadataResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAssetStatisticsResponse : OperationResponse<AssetStatsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAssetStatisticsResponseSuccess(
    override val body: AssetStatsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetStatisticsResponse(),
      OperationResponseSuccess<AssetStatsResponseDto>

  @Serializable
  public data class GetAssetStatisticsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetStatisticsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAssetInfoResponse : OperationResponse<AssetResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAssetInfoResponseSuccess(
    override val body: AssetResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetInfoResponse(),
      OperationResponseSuccess<AssetResponseDto>

  @Serializable
  public data class GetAssetInfoResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetInfoResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateAssetResponse : OperationResponse<AssetResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateAssetResponseSuccess(
    override val body: AssetResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAssetResponse(),
      OperationResponseSuccess<AssetResponseDto>

  @Serializable
  public data class UpdateAssetResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAssetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAssetEditsResponse : OperationResponse<AssetEditsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAssetEditsResponseSuccess(
    override val body: AssetEditsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetEditsResponse(),
      OperationResponseSuccess<AssetEditsResponseDto>

  @Serializable
  public data class GetAssetEditsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetEditsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class EditAssetResponse : OperationResponse<AssetEditsResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class EditAssetResponseSuccess(
    override val body: AssetEditsResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : EditAssetResponse(),
      OperationResponseSuccess<AssetEditsResponseDto>

  @Serializable
  public data class EditAssetResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : EditAssetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RemoveAssetEditsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RemoveAssetEditsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveAssetEditsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class RemoveAssetEditsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemoveAssetEditsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAssetMetadataResponse : OperationResponse<List<AssetMetadataResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAssetMetadataResponseSuccess(
    override val body: List<AssetMetadataResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetMetadataResponse(),
      OperationResponseSuccess<List<AssetMetadataResponseDto>>

  @Serializable
  public data class GetAssetMetadataResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetMetadataResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateAssetMetadataResponse : OperationResponse<List<AssetMetadataResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateAssetMetadataResponseSuccess(
    override val body: List<AssetMetadataResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAssetMetadataResponse(),
      OperationResponseSuccess<List<AssetMetadataResponseDto>>

  @Serializable
  public data class UpdateAssetMetadataResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAssetMetadataResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAssetMetadataByKeyResponse : OperationResponse<AssetMetadataResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAssetMetadataByKeyResponseSuccess(
    override val body: AssetMetadataResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetMetadataByKeyResponse(),
      OperationResponseSuccess<AssetMetadataResponseDto>

  @Serializable
  public data class GetAssetMetadataByKeyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetMetadataByKeyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteAssetMetadataResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteAssetMetadataResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAssetMetadataResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteAssetMetadataResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAssetMetadataResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAssetOcrResponse : OperationResponse<List<AssetOcrResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAssetOcrResponseSuccess(
    override val body: List<AssetOcrResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetOcrResponse(),
      OperationResponseSuccess<List<AssetOcrResponseDto>>

  @Serializable
  public data class GetAssetOcrResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetOcrResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DownloadAssetResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DownloadAssetResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadAssetResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class DownloadAssetResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadAssetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ViewAssetResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ViewAssetResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ViewAssetResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class ViewAssetResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ViewAssetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class PlayAssetVideoResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PlayAssetVideoResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PlayAssetVideoResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class PlayAssetVideoResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PlayAssetVideoResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMainPlaylistResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMainPlaylistResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMainPlaylistResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class GetMainPlaylistResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMainPlaylistResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class EndSessionResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class EndSessionResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : EndSessionResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class EndSessionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : EndSessionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMediaPlaylistResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMediaPlaylistResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMediaPlaylistResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class GetMediaPlaylistResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMediaPlaylistResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetSegmentResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSegmentResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSegmentResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class GetSegmentResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSegmentResponse(),
      OperationResponseUnknownFailure
}

public fun AssetsClient(configuration: ClientConfiguration = defaultClientConfiguration): AssetsClient = DefaultAssetsClient(configuration)

public class DefaultAssetsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AssetsClient {
  override suspend fun updateAssets(request: AssetBulkUpdateDto): AssetsClient.UpdateAssetsResponse {
    try {
      val response = configuration.client.put("assets") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> AssetsClient.UpdateAssetsResponseSuccess(response.headers)
        else -> AssetsClient.UpdateAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.UpdateAssetsResponseUnknownFailure(500)
    }
  }

  override suspend fun uploadAsset(
    form: AssetsClient.UploadAssetForm,
    key: String?,
    slug: String?,
    xImmichChecksum: String?,
  ): AssetsClient.UploadAssetResponse {
    try {
      val response = configuration.client.post("assets") {
        if (xImmichChecksum != null) {
          setHeader("x-immich-checksum", xImmichChecksum)
        }
        url {
          if (key != null) {
            parameters.append("key", key)
          }
          if (slug != null) {
            parameters.append("slug", slug)
          }
        }
        setBody(MultiPartFormDataContent(formData {
        append("assetData", form.assetData.bytes, Headers.build {
          append(HttpHeaders.ContentType, form.assetData.contentType.toString())
          append(HttpHeaders.ContentDisposition, "form-data; name=\"assetData\"; filename=\"" + form.assetData.filename + "\"")
        })
        form.duration?.let { value ->
          append("duration", value.toString())
        }
        append("fileCreatedAt", form.fileCreatedAt)
        append("fileModifiedAt", form.fileModifiedAt)
        form.filename?.let { value ->
          append("filename", value)
        }
        form.isFavorite?.let { value ->
          append("isFavorite", value.toString())
        }
        form.livePhotoVideoId?.let { value ->
          append("livePhotoVideoId", value)
        }
        form.metadata?.let { value ->
          append("metadata", value.toString())
        }
        form.sidecarData?.let { value ->
          append("sidecarData", value.bytes, Headers.build {
            append(HttpHeaders.ContentType, value.contentType.toString())
            append(HttpHeaders.ContentDisposition, "form-data; name=\"sidecarData\"; filename=\"" + value.filename + "\"")
          })
        }
        form.visibility?.let { value ->
          append("visibility", value.toString())
        }
        }))
      }
      return when (response.status.value) {
        200, 201 -> AssetsClient.UploadAssetResponseSuccess(response.body<AssetMediaResponseDto>(), response.headers)
        else -> AssetsClient.UploadAssetResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.UploadAssetResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteAssets(request: AssetBulkDeleteDto): AssetsClient.DeleteAssetsResponse {
    try {
      val response = configuration.client.delete("assets") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> AssetsClient.DeleteAssetsResponseSuccess(response.headers)
        else -> AssetsClient.DeleteAssetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.DeleteAssetsResponseUnknownFailure(500)
    }
  }

  override suspend fun checkBulkUpload(request: AssetBulkUploadCheckDto): AssetsClient.CheckBulkUploadResponse {
    try {
      val response = configuration.client.post("assets/bulk-upload-check") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AssetsClient.CheckBulkUploadResponseSuccess(response.body<AssetBulkUploadCheckResponseDto>(), response.headers)
        else -> AssetsClient.CheckBulkUploadResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.CheckBulkUploadResponseUnknownFailure(500)
    }
  }

  override suspend fun copyAsset(request: AssetCopyDto): AssetsClient.CopyAssetResponse {
    try {
      val response = configuration.client.put("assets/copy") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> AssetsClient.CopyAssetResponseSuccess(response.headers)
        else -> AssetsClient.CopyAssetResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.CopyAssetResponseUnknownFailure(500)
    }
  }

  override suspend fun runAssetJobs(request: AssetJobsDto): AssetsClient.RunAssetJobsResponse {
    try {
      val response = configuration.client.post("assets/jobs") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> AssetsClient.RunAssetJobsResponseSuccess(response.headers)
        else -> AssetsClient.RunAssetJobsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.RunAssetJobsResponseUnknownFailure(500)
    }
  }

  override suspend fun updateBulkAssetMetadata(request: AssetMetadataBulkUpsertDto): AssetsClient.UpdateBulkAssetMetadataResponse {
    try {
      val response = configuration.client.put("assets/metadata") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AssetsClient.UpdateBulkAssetMetadataResponseSuccess(response.body<List<AssetMetadataBulkResponseDto>>(), response.headers)
        else -> AssetsClient.UpdateBulkAssetMetadataResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.UpdateBulkAssetMetadataResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteBulkAssetMetadata(request: AssetMetadataBulkDeleteDto): AssetsClient.DeleteBulkAssetMetadataResponse {
    try {
      val response = configuration.client.delete("assets/metadata") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> AssetsClient.DeleteBulkAssetMetadataResponseSuccess(response.headers)
        else -> AssetsClient.DeleteBulkAssetMetadataResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.DeleteBulkAssetMetadataResponseUnknownFailure(500)
    }
  }

  override suspend fun getAssetStatistics(
    isFavorite: Boolean?,
    isTrashed: Boolean?,
    visibility: AssetVisibility?,
  ): AssetsClient.GetAssetStatisticsResponse {
    try {
      val response = configuration.client.`get`("assets/statistics") {
        url {
          if (isFavorite != null) {
            parameters.append("isFavorite", isFavorite.toString())
          }
          if (isTrashed != null) {
            parameters.append("isTrashed", isTrashed.toString())
          }
          if (visibility != null) {
            parameters.append("visibility", visibility.serialName())
          }
        }
      }
      return when (response.status.value) {
        200 -> AssetsClient.GetAssetStatisticsResponseSuccess(response.body<AssetStatsResponseDto>(), response.headers)
        else -> AssetsClient.GetAssetStatisticsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.GetAssetStatisticsResponseUnknownFailure(500)
    }
  }

  override suspend fun getAssetInfo(
    id: String,
    key: String?,
    slug: String?,
  ): AssetsClient.GetAssetInfoResponse {
    try {
      val response = configuration.client.`get`("assets/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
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
        200 -> AssetsClient.GetAssetInfoResponseSuccess(response.body<AssetResponseDto>(), response.headers)
        else -> AssetsClient.GetAssetInfoResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.GetAssetInfoResponseUnknownFailure(500)
    }
  }

  override suspend fun updateAsset(request: UpdateAssetDto, id: String): AssetsClient.UpdateAssetResponse {
    try {
      val response = configuration.client.put("assets/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AssetsClient.UpdateAssetResponseSuccess(response.body<AssetResponseDto>(), response.headers)
        else -> AssetsClient.UpdateAssetResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.UpdateAssetResponseUnknownFailure(500)
    }
  }

  override suspend fun getAssetEdits(id: String): AssetsClient.GetAssetEditsResponse {
    try {
      val response = configuration.client.`get`("assets/{id}/edits".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> AssetsClient.GetAssetEditsResponseSuccess(response.body<AssetEditsResponseDto>(), response.headers)
        else -> AssetsClient.GetAssetEditsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.GetAssetEditsResponseUnknownFailure(500)
    }
  }

  override suspend fun editAsset(request: AssetEditsCreateDto, id: String): AssetsClient.EditAssetResponse {
    try {
      val response = configuration.client.put("assets/{id}/edits".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AssetsClient.EditAssetResponseSuccess(response.body<AssetEditsResponseDto>(), response.headers)
        else -> AssetsClient.EditAssetResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.EditAssetResponseUnknownFailure(500)
    }
  }

  override suspend fun removeAssetEdits(id: String): AssetsClient.RemoveAssetEditsResponse {
    try {
      val response = configuration.client.delete("assets/{id}/edits".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> AssetsClient.RemoveAssetEditsResponseSuccess(response.headers)
        else -> AssetsClient.RemoveAssetEditsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.RemoveAssetEditsResponseUnknownFailure(500)
    }
  }

  override suspend fun getAssetMetadata(id: String): AssetsClient.GetAssetMetadataResponse {
    try {
      val response = configuration.client.`get`("assets/{id}/metadata".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> AssetsClient.GetAssetMetadataResponseSuccess(response.body<List<AssetMetadataResponseDto>>(), response.headers)
        else -> AssetsClient.GetAssetMetadataResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.GetAssetMetadataResponseUnknownFailure(500)
    }
  }

  override suspend fun updateAssetMetadata(request: AssetMetadataUpsertDto, id: String): AssetsClient.UpdateAssetMetadataResponse {
    try {
      val response = configuration.client.put("assets/{id}/metadata".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AssetsClient.UpdateAssetMetadataResponseSuccess(response.body<List<AssetMetadataResponseDto>>(), response.headers)
        else -> AssetsClient.UpdateAssetMetadataResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.UpdateAssetMetadataResponseUnknownFailure(500)
    }
  }

  override suspend fun getAssetMetadataByKey(id: String, key: String): AssetsClient.GetAssetMetadataByKeyResponse {
    try {
      val response = configuration.client.`get`("assets/{id}/metadata/{key}".replace("/{id}", "/${id.encodeURLPathPart()}").replace("/{key}", "/${key.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> AssetsClient.GetAssetMetadataByKeyResponseSuccess(response.body<AssetMetadataResponseDto>(), response.headers)
        else -> AssetsClient.GetAssetMetadataByKeyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.GetAssetMetadataByKeyResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteAssetMetadata(id: String, key: String): AssetsClient.DeleteAssetMetadataResponse {
    try {
      val response = configuration.client.delete("assets/{id}/metadata/{key}".replace("/{id}", "/${id.encodeURLPathPart()}").replace("/{key}", "/${key.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> AssetsClient.DeleteAssetMetadataResponseSuccess(response.headers)
        else -> AssetsClient.DeleteAssetMetadataResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.DeleteAssetMetadataResponseUnknownFailure(500)
    }
  }

  override suspend fun getAssetOcr(id: String): AssetsClient.GetAssetOcrResponse {
    try {
      val response = configuration.client.`get`("assets/{id}/ocr".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> AssetsClient.GetAssetOcrResponseSuccess(response.body<List<AssetOcrResponseDto>>(), response.headers)
        else -> AssetsClient.GetAssetOcrResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.GetAssetOcrResponseUnknownFailure(500)
    }
  }

  override suspend fun downloadAsset(
    id: String,
    edited: Boolean?,
    key: String?,
    slug: String?,
  ): AssetsClient.DownloadAssetResponse {
    try {
      val response = configuration.client.`get`("assets/{id}/original".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
        url {
          if (edited != null) {
            parameters.append("edited", edited.toString())
          }
          if (key != null) {
            parameters.append("key", key)
          }
          if (slug != null) {
            parameters.append("slug", slug)
          }
        }
      }
      return when (response.status.value) {
        200 -> AssetsClient.DownloadAssetResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> AssetsClient.DownloadAssetResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.DownloadAssetResponseUnknownFailure(500)
    }
  }

  override suspend fun viewAsset(
    id: String,
    edited: Boolean?,
    key: String?,
    size: AssetMediaSize?,
    slug: String?,
  ): AssetsClient.ViewAssetResponse {
    try {
      val response = configuration.client.`get`("assets/{id}/thumbnail".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
        url {
          if (edited != null) {
            parameters.append("edited", edited.toString())
          }
          if (key != null) {
            parameters.append("key", key)
          }
          if (size != null) {
            parameters.append("size", size.serialName())
          }
          if (slug != null) {
            parameters.append("slug", slug)
          }
        }
      }
      return when (response.status.value) {
        200 -> AssetsClient.ViewAssetResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> AssetsClient.ViewAssetResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.ViewAssetResponseUnknownFailure(500)
    }
  }

  override suspend fun playAssetVideo(
    id: String,
    key: String?,
    slug: String?,
  ): AssetsClient.PlayAssetVideoResponse {
    try {
      val response = configuration.client.`get`("assets/{id}/video/playback".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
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
        200 -> AssetsClient.PlayAssetVideoResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> AssetsClient.PlayAssetVideoResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.PlayAssetVideoResponseUnknownFailure(500)
    }
  }

  override suspend fun getMainPlaylist(
    id: String,
    key: String?,
    slug: String?,
  ): AssetsClient.GetMainPlaylistResponse {
    try {
      val response = configuration.client.`get`("assets/{id}/video/stream/main.m3u8".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("application/vnd.apple.mpegurl"))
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
        200 -> AssetsClient.GetMainPlaylistResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> AssetsClient.GetMainPlaylistResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.GetMainPlaylistResponseUnknownFailure(500)
    }
  }

  override suspend fun endSession(
    id: String,
    sessionId: String,
    key: String?,
    slug: String?,
  ): AssetsClient.EndSessionResponse {
    try {
      val response = configuration.client.delete("assets/{id}/video/stream/{sessionId}".replace("/{id}", "/${id.encodeURLPathPart()}").replace("/{sessionId}", "/${sessionId.encodeURLPathPart()}")) {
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
        204 -> AssetsClient.EndSessionResponseSuccess(response.headers)
        else -> AssetsClient.EndSessionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.EndSessionResponseUnknownFailure(500)
    }
  }

  override suspend fun getMediaPlaylist(
    id: String,
    sessionId: String,
    variantIndex: Long,
    key: String?,
    slug: String?,
    xImmichHlsPos: Double?,
  ): AssetsClient.GetMediaPlaylistResponse {
    try {
      val response = configuration.client.`get`("assets/{id}/video/stream/{sessionId}/{variantIndex}/playlist.m3u8".replace("/{id}", "/${id.encodeURLPathPart()}").replace("/{sessionId}", "/${sessionId.encodeURLPathPart()}").replace("/{variantIndex}", "/${variantIndex.toString().encodeURLPathPart()}")) {
        accept(ContentType.parse("application/vnd.apple.mpegurl"))
        if (xImmichHlsPos != null) {
          setHeader("x-immich-hls-pos", xImmichHlsPos)
        }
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
        200 -> AssetsClient.GetMediaPlaylistResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> AssetsClient.GetMediaPlaylistResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.GetMediaPlaylistResponseUnknownFailure(500)
    }
  }

  override suspend fun getSegment(
    filename: String,
    id: String,
    sessionId: String,
    variantIndex: Long,
    key: String?,
    slug: String?,
    xImmichHlsMsn: Long?,
  ): AssetsClient.GetSegmentResponse {
    try {
      val response = configuration.client.`get`("assets/{id}/video/stream/{sessionId}/{variantIndex}/{filename}".replace("/{filename}", "/${filename.encodeURLPathPart()}").replace("/{id}", "/${id.encodeURLPathPart()}").replace("/{sessionId}", "/${sessionId.encodeURLPathPart()}").replace("/{variantIndex}", "/${variantIndex.toString().encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
        if (xImmichHlsMsn != null) {
          setHeader("x-immich-hls-msn", xImmichHlsMsn)
        }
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
        200 -> AssetsClient.GetSegmentResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> AssetsClient.GetSegmentResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AssetsClient.GetSegmentResponseUnknownFailure(500)
    }
  }
}
