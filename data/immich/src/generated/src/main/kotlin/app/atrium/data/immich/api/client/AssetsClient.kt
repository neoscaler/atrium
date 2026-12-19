package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.AssetResponseDto
import app.atrium.`data`.immich.api.model.AssetStatsResponseDto
import app.atrium.`data`.immich.api.model.AssetVisibility
import app.atrium.`data`.immich.api.model.UpdateAssetDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface AssetsClient {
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
}

public fun AssetsClient(configuration: ClientConfiguration = defaultClientConfiguration): AssetsClient = DefaultAssetsClient(configuration)

public class DefaultAssetsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AssetsClient {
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
      val response = configuration.client.patch("assets/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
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
}
