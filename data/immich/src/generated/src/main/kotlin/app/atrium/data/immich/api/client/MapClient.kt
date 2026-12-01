package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.MapMarkerResponseDto
import app.atrium.`data`.immich.api.model.MapReverseGeocodeResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Boolean
import kotlin.Double
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface MapClient {
  /**
   * Retrieve map markers
   */
  public suspend fun getMapMarkers(
    fileCreatedAfter: String? = null,
    fileCreatedBefore: String? = null,
    isArchived: Boolean? = null,
    isFavorite: Boolean? = null,
    withPartners: Boolean? = null,
    withSharedAlbums: Boolean? = null,
  ): GetMapMarkersResponse

  /**
   * Reverse geocode coordinates
   */
  public suspend fun reverseGeocode(lat: Double, lon: Double): ReverseGeocodeResponse

  @Serializable
  public sealed class GetMapMarkersResponse : OperationResponse<List<MapMarkerResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMapMarkersResponseSuccess(
    override val body: List<MapMarkerResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMapMarkersResponse(),
      OperationResponseSuccess<List<MapMarkerResponseDto>>

  @Serializable
  public data class GetMapMarkersResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMapMarkersResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ReverseGeocodeResponse : OperationResponse<List<MapReverseGeocodeResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ReverseGeocodeResponseSuccess(
    override val body: List<MapReverseGeocodeResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReverseGeocodeResponse(),
      OperationResponseSuccess<List<MapReverseGeocodeResponseDto>>

  @Serializable
  public data class ReverseGeocodeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReverseGeocodeResponse(),
      OperationResponseUnknownFailure
}

public fun MapClient(configuration: ClientConfiguration = defaultClientConfiguration): MapClient = DefaultMapClient(configuration)

public class DefaultMapClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : MapClient {
  override suspend fun getMapMarkers(
    fileCreatedAfter: String?,
    fileCreatedBefore: String?,
    isArchived: Boolean?,
    isFavorite: Boolean?,
    withPartners: Boolean?,
    withSharedAlbums: Boolean?,
  ): MapClient.GetMapMarkersResponse {
    try {
      val response = configuration.client.`get`("map/markers") {
        url {
          if (fileCreatedAfter != null) {
            parameters.append("fileCreatedAfter", fileCreatedAfter)
          }
          if (fileCreatedBefore != null) {
            parameters.append("fileCreatedBefore", fileCreatedBefore)
          }
          if (isArchived != null) {
            parameters.append("isArchived", isArchived.toString())
          }
          if (isFavorite != null) {
            parameters.append("isFavorite", isFavorite.toString())
          }
          if (withPartners != null) {
            parameters.append("withPartners", withPartners.toString())
          }
          if (withSharedAlbums != null) {
            parameters.append("withSharedAlbums", withSharedAlbums.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> MapClient.GetMapMarkersResponseSuccess(response.body<List<MapMarkerResponseDto>>(), response.headers)
        else -> MapClient.GetMapMarkersResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MapClient.GetMapMarkersResponseUnknownFailure(500)
    }
  }

  override suspend fun reverseGeocode(lat: Double, lon: Double): MapClient.ReverseGeocodeResponse {
    try {
      val response = configuration.client.`get`("map/reverse-geocode") {
        url {
          parameters.append("lat", lat.toString())
          parameters.append("lon", lon.toString())
        }
      }
      return when (response.status.value) {
        200 -> MapClient.ReverseGeocodeResponseSuccess(response.body<List<MapReverseGeocodeResponseDto>>(), response.headers)
        else -> MapClient.ReverseGeocodeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MapClient.ReverseGeocodeResponseUnknownFailure(500)
    }
  }
}
