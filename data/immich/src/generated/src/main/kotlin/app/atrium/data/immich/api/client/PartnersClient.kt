package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.PartnerCreateDto
import app.atrium.`data`.immich.api.model.PartnerDirection
import app.atrium.`data`.immich.api.model.PartnerResponseDto
import app.atrium.`data`.immich.api.model.PartnerUpdateDto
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

public interface PartnersClient {
  /**
   * Retrieve partners
   */
  public suspend fun getPartners(direction: PartnerDirection): GetPartnersResponse

  /**
   * Create a partner
   */
  public suspend fun createPartner(request: PartnerCreateDto): CreatePartnerResponse

  /**
   * Update a partner
   */
  public suspend fun updatePartner(request: PartnerUpdateDto, id: String): UpdatePartnerResponse

  /**
   * Remove a partner
   */
  public suspend fun removePartner(id: String): RemovePartnerResponse

  @Serializable
  public sealed class GetPartnersResponse : OperationResponse<List<PartnerResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPartnersResponseSuccess(
    override val body: List<PartnerResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPartnersResponse(),
      OperationResponseSuccess<List<PartnerResponseDto>>

  @Serializable
  public data class GetPartnersResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPartnersResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreatePartnerResponse : OperationResponse<PartnerResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreatePartnerResponseSuccess(
    override val body: PartnerResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreatePartnerResponse(),
      OperationResponseSuccess<PartnerResponseDto>

  @Serializable
  public data class CreatePartnerResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreatePartnerResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdatePartnerResponse : OperationResponse<PartnerResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdatePartnerResponseSuccess(
    override val body: PartnerResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePartnerResponse(),
      OperationResponseSuccess<PartnerResponseDto>

  @Serializable
  public data class UpdatePartnerResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePartnerResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class RemovePartnerResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class RemovePartnerResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemovePartnerResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class RemovePartnerResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : RemovePartnerResponse(),
      OperationResponseUnknownFailure
}

public fun PartnersClient(configuration: ClientConfiguration = defaultClientConfiguration): PartnersClient = DefaultPartnersClient(configuration)

public class DefaultPartnersClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PartnersClient {
  override suspend fun getPartners(direction: PartnerDirection): PartnersClient.GetPartnersResponse {
    try {
      val response = configuration.client.`get`("partners") {
        url {
          parameters.append("direction", direction.serialName())
        }
      }
      return when (response.status.value) {
        200 -> PartnersClient.GetPartnersResponseSuccess(response.body<List<PartnerResponseDto>>(), response.headers)
        else -> PartnersClient.GetPartnersResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PartnersClient.GetPartnersResponseUnknownFailure(500)
    }
  }

  override suspend fun createPartner(request: PartnerCreateDto): PartnersClient.CreatePartnerResponse {
    try {
      val response = configuration.client.post("partners") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> PartnersClient.CreatePartnerResponseSuccess(response.body<PartnerResponseDto>(), response.headers)
        else -> PartnersClient.CreatePartnerResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PartnersClient.CreatePartnerResponseUnknownFailure(500)
    }
  }

  override suspend fun updatePartner(request: PartnerUpdateDto, id: String): PartnersClient.UpdatePartnerResponse {
    try {
      val response = configuration.client.put("partners/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> PartnersClient.UpdatePartnerResponseSuccess(response.body<PartnerResponseDto>(), response.headers)
        else -> PartnersClient.UpdatePartnerResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PartnersClient.UpdatePartnerResponseUnknownFailure(500)
    }
  }

  override suspend fun removePartner(id: String): PartnersClient.RemovePartnerResponse {
    try {
      val response = configuration.client.delete("partners/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> PartnersClient.RemovePartnerResponseSuccess(response.headers)
        else -> PartnersClient.RemovePartnerResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PartnersClient.RemovePartnerResponseUnknownFailure(500)
    }
  }
}
