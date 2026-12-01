package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.ClusterGroupRequestCreateDto
import app.atrium.`data`.immich.api.model.ClusterGroupRequestResponseDto
import app.atrium.`data`.immich.api.model.UserResponseDto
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

public interface ClusterGroupsClient {
  /**
   * Retrieve cluster group requests
   */
  public suspend fun getClusterGroupRequests(): GetClusterGroupRequestsResponse

  /**
   * Decline a cluster group request
   */
  public suspend fun deleteClusterGroupRequest(id: String): DeleteClusterGroupRequestResponse

  /**
   * Accept a cluster group request
   */
  public suspend fun acceptClusterGroupRequest(id: String): AcceptClusterGroupRequestResponse

  /**
   * Leave a cluster group
   */
  public suspend fun leaveClusterGroup(id: String): LeaveClusterGroupResponse

  /**
   * Regenerate people of users in cluster group
   */
  public suspend fun clusterGroupRegeneratePeople(id: String): ClusterGroupRegeneratePeopleResponse

  /**
   * Retrieve the requests sent by a cluster group
   */
  public suspend fun getClusterGroupRequestsForGroup(id: String): GetClusterGroupRequestsForGroupResponse

  /**
   * Create a cluster group request
   */
  public suspend fun createClusterGroupRequest(request: ClusterGroupRequestCreateDto, id: String): CreateClusterGroupRequestResponse

  /**
   * Retrieve the users of a cluster group
   */
  public suspend fun getClusterGroupUsers(id: String): GetClusterGroupUsersResponse

  @Serializable
  public sealed class GetClusterGroupRequestsResponse : OperationResponse<List<ClusterGroupRequestResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetClusterGroupRequestsResponseSuccess(
    override val body: List<ClusterGroupRequestResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetClusterGroupRequestsResponse(),
      OperationResponseSuccess<List<ClusterGroupRequestResponseDto>>

  @Serializable
  public data class GetClusterGroupRequestsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetClusterGroupRequestsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteClusterGroupRequestResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteClusterGroupRequestResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteClusterGroupRequestResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteClusterGroupRequestResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteClusterGroupRequestResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class AcceptClusterGroupRequestResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AcceptClusterGroupRequestResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AcceptClusterGroupRequestResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class AcceptClusterGroupRequestResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AcceptClusterGroupRequestResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class LeaveClusterGroupResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class LeaveClusterGroupResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LeaveClusterGroupResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class LeaveClusterGroupResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LeaveClusterGroupResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ClusterGroupRegeneratePeopleResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ClusterGroupRegeneratePeopleResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ClusterGroupRegeneratePeopleResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ClusterGroupRegeneratePeopleResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ClusterGroupRegeneratePeopleResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetClusterGroupRequestsForGroupResponse : OperationResponse<List<ClusterGroupRequestResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetClusterGroupRequestsForGroupResponseSuccess(
    override val body: List<ClusterGroupRequestResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetClusterGroupRequestsForGroupResponse(),
      OperationResponseSuccess<List<ClusterGroupRequestResponseDto>>

  @Serializable
  public data class GetClusterGroupRequestsForGroupResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetClusterGroupRequestsForGroupResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateClusterGroupRequestResponse : OperationResponse<ClusterGroupRequestResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateClusterGroupRequestResponseSuccess(
    override val body: ClusterGroupRequestResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateClusterGroupRequestResponse(),
      OperationResponseSuccess<ClusterGroupRequestResponseDto>

  @Serializable
  public data class CreateClusterGroupRequestResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateClusterGroupRequestResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetClusterGroupUsersResponse : OperationResponse<List<UserResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetClusterGroupUsersResponseSuccess(
    override val body: List<UserResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetClusterGroupUsersResponse(),
      OperationResponseSuccess<List<UserResponseDto>>

  @Serializable
  public data class GetClusterGroupUsersResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetClusterGroupUsersResponse(),
      OperationResponseUnknownFailure
}

public fun ClusterGroupsClient(configuration: ClientConfiguration = defaultClientConfiguration): ClusterGroupsClient = DefaultClusterGroupsClient(configuration)

public class DefaultClusterGroupsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ClusterGroupsClient {
  override suspend fun getClusterGroupRequests(): ClusterGroupsClient.GetClusterGroupRequestsResponse {
    try {
      val response = configuration.client.`get`("cluster-groups/requests") {
      }
      return when (response.status.value) {
        200 -> ClusterGroupsClient.GetClusterGroupRequestsResponseSuccess(response.body<List<ClusterGroupRequestResponseDto>>(), response.headers)
        else -> ClusterGroupsClient.GetClusterGroupRequestsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ClusterGroupsClient.GetClusterGroupRequestsResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteClusterGroupRequest(id: String): ClusterGroupsClient.DeleteClusterGroupRequestResponse {
    try {
      val response = configuration.client.delete("cluster-groups/requests/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> ClusterGroupsClient.DeleteClusterGroupRequestResponseSuccess(response.headers)
        else -> ClusterGroupsClient.DeleteClusterGroupRequestResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ClusterGroupsClient.DeleteClusterGroupRequestResponseUnknownFailure(500)
    }
  }

  override suspend fun acceptClusterGroupRequest(id: String): ClusterGroupsClient.AcceptClusterGroupRequestResponse {
    try {
      val response = configuration.client.post("cluster-groups/requests/{id}/accept".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> ClusterGroupsClient.AcceptClusterGroupRequestResponseSuccess(response.headers)
        else -> ClusterGroupsClient.AcceptClusterGroupRequestResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ClusterGroupsClient.AcceptClusterGroupRequestResponseUnknownFailure(500)
    }
  }

  override suspend fun leaveClusterGroup(id: String): ClusterGroupsClient.LeaveClusterGroupResponse {
    try {
      val response = configuration.client.post("cluster-groups/{id}/leave".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> ClusterGroupsClient.LeaveClusterGroupResponseSuccess(response.headers)
        else -> ClusterGroupsClient.LeaveClusterGroupResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ClusterGroupsClient.LeaveClusterGroupResponseUnknownFailure(500)
    }
  }

  override suspend fun clusterGroupRegeneratePeople(id: String): ClusterGroupsClient.ClusterGroupRegeneratePeopleResponse {
    try {
      val response = configuration.client.post("cluster-groups/{id}/regenerate-people".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> ClusterGroupsClient.ClusterGroupRegeneratePeopleResponseSuccess(response.headers)
        else -> ClusterGroupsClient.ClusterGroupRegeneratePeopleResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ClusterGroupsClient.ClusterGroupRegeneratePeopleResponseUnknownFailure(500)
    }
  }

  override suspend fun getClusterGroupRequestsForGroup(id: String): ClusterGroupsClient.GetClusterGroupRequestsForGroupResponse {
    try {
      val response = configuration.client.`get`("cluster-groups/{id}/requests".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> ClusterGroupsClient.GetClusterGroupRequestsForGroupResponseSuccess(response.body<List<ClusterGroupRequestResponseDto>>(), response.headers)
        else -> ClusterGroupsClient.GetClusterGroupRequestsForGroupResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ClusterGroupsClient.GetClusterGroupRequestsForGroupResponseUnknownFailure(500)
    }
  }

  override suspend fun createClusterGroupRequest(request: ClusterGroupRequestCreateDto, id: String): ClusterGroupsClient.CreateClusterGroupRequestResponse {
    try {
      val response = configuration.client.put("cluster-groups/{id}/requests".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ClusterGroupsClient.CreateClusterGroupRequestResponseSuccess(response.body<ClusterGroupRequestResponseDto>(), response.headers)
        else -> ClusterGroupsClient.CreateClusterGroupRequestResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ClusterGroupsClient.CreateClusterGroupRequestResponseUnknownFailure(500)
    }
  }

  override suspend fun getClusterGroupUsers(id: String): ClusterGroupsClient.GetClusterGroupUsersResponse {
    try {
      val response = configuration.client.`get`("cluster-groups/{id}/users".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> ClusterGroupsClient.GetClusterGroupUsersResponseSuccess(response.body<List<UserResponseDto>>(), response.headers)
        else -> ClusterGroupsClient.GetClusterGroupUsersResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ClusterGroupsClient.GetClusterGroupUsersResponseUnknownFailure(500)
    }
  }
}
