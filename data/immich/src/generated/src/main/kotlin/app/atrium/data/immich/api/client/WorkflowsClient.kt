package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.WorkflowCreateDto
import app.atrium.`data`.immich.api.model.WorkflowLogEntryDto
import app.atrium.`data`.immich.api.model.WorkflowResponseDto
import app.atrium.`data`.immich.api.model.WorkflowResult
import app.atrium.`data`.immich.api.model.WorkflowShareResponseDto
import app.atrium.`data`.immich.api.model.WorkflowTrigger
import app.atrium.`data`.immich.api.model.WorkflowTriggerResponseDto
import app.atrium.`data`.immich.api.model.WorkflowUpdateDto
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
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface WorkflowsClient {
  /**
   * List all workflows
   */
  public suspend fun searchWorkflows(
    description: String? = null,
    enabled: Boolean? = null,
    id: String? = null,
    logging: Boolean? = null,
    name: String? = null,
    trigger: WorkflowTrigger? = null,
  ): SearchWorkflowsResponse

  /**
   * Create a workflow
   */
  public suspend fun createWorkflow(request: WorkflowCreateDto): CreateWorkflowResponse

  /**
   * List all workflow triggers
   */
  public suspend fun getWorkflowTriggers(): GetWorkflowTriggersResponse

  /**
   * Retrieve a workflow
   */
  public suspend fun getWorkflow(id: String): GetWorkflowResponse

  /**
   * Update a workflow
   */
  public suspend fun updateWorkflow(request: WorkflowUpdateDto, id: String): UpdateWorkflowResponse

  /**
   * Delete a workflow
   */
  public suspend fun deleteWorkflow(id: String): DeleteWorkflowResponse

  /**
   * Retrieve workflow logs
   */
  public suspend fun getWorkflowLogs(
    id: String,
    before: String? = null,
    limit: Long? = 50,
    result: WorkflowResult? = null,
  ): GetWorkflowLogsResponse

  /**
   * Retrieve a workflow
   */
  public suspend fun getWorkflowForShare(id: String): GetWorkflowForShareResponse

  @Serializable
  public sealed class SearchWorkflowsResponse : OperationResponse<List<WorkflowResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchWorkflowsResponseSuccess(
    override val body: List<WorkflowResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchWorkflowsResponse(),
      OperationResponseSuccess<List<WorkflowResponseDto>>

  @Serializable
  public data class SearchWorkflowsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchWorkflowsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateWorkflowResponse : OperationResponse<WorkflowResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateWorkflowResponseSuccess(
    override val body: WorkflowResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateWorkflowResponse(),
      OperationResponseSuccess<WorkflowResponseDto>

  @Serializable
  public data class CreateWorkflowResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateWorkflowResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetWorkflowTriggersResponse : OperationResponse<List<WorkflowTriggerResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetWorkflowTriggersResponseSuccess(
    override val body: List<WorkflowTriggerResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetWorkflowTriggersResponse(),
      OperationResponseSuccess<List<WorkflowTriggerResponseDto>>

  @Serializable
  public data class GetWorkflowTriggersResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetWorkflowTriggersResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetWorkflowResponse : OperationResponse<WorkflowResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetWorkflowResponseSuccess(
    override val body: WorkflowResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetWorkflowResponse(),
      OperationResponseSuccess<WorkflowResponseDto>

  @Serializable
  public data class GetWorkflowResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetWorkflowResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateWorkflowResponse : OperationResponse<WorkflowResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateWorkflowResponseSuccess(
    override val body: WorkflowResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateWorkflowResponse(),
      OperationResponseSuccess<WorkflowResponseDto>

  @Serializable
  public data class UpdateWorkflowResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateWorkflowResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteWorkflowResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteWorkflowResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteWorkflowResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteWorkflowResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteWorkflowResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetWorkflowLogsResponse : OperationResponse<List<WorkflowLogEntryDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetWorkflowLogsResponseSuccess(
    override val body: List<WorkflowLogEntryDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetWorkflowLogsResponse(),
      OperationResponseSuccess<List<WorkflowLogEntryDto>>

  @Serializable
  public data class GetWorkflowLogsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetWorkflowLogsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetWorkflowForShareResponse : OperationResponse<WorkflowShareResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetWorkflowForShareResponseSuccess(
    override val body: WorkflowShareResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetWorkflowForShareResponse(),
      OperationResponseSuccess<WorkflowShareResponseDto>

  @Serializable
  public data class GetWorkflowForShareResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetWorkflowForShareResponse(),
      OperationResponseUnknownFailure
}

public fun WorkflowsClient(configuration: ClientConfiguration = defaultClientConfiguration): WorkflowsClient = DefaultWorkflowsClient(configuration)

public class DefaultWorkflowsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : WorkflowsClient {
  override suspend fun searchWorkflows(
    description: String?,
    enabled: Boolean?,
    id: String?,
    logging: Boolean?,
    name: String?,
    trigger: WorkflowTrigger?,
  ): WorkflowsClient.SearchWorkflowsResponse {
    try {
      val response = configuration.client.`get`("workflows") {
        url {
          if (description != null) {
            parameters.append("description", description)
          }
          if (enabled != null) {
            parameters.append("enabled", enabled.toString())
          }
          if (id != null) {
            parameters.append("id", id)
          }
          if (logging != null) {
            parameters.append("logging", logging.toString())
          }
          if (name != null) {
            parameters.append("name", name)
          }
          if (trigger != null) {
            parameters.append("trigger", trigger.serialName())
          }
        }
      }
      return when (response.status.value) {
        200 -> WorkflowsClient.SearchWorkflowsResponseSuccess(response.body<List<WorkflowResponseDto>>(), response.headers)
        else -> WorkflowsClient.SearchWorkflowsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return WorkflowsClient.SearchWorkflowsResponseUnknownFailure(500)
    }
  }

  override suspend fun createWorkflow(request: WorkflowCreateDto): WorkflowsClient.CreateWorkflowResponse {
    try {
      val response = configuration.client.post("workflows") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> WorkflowsClient.CreateWorkflowResponseSuccess(response.body<WorkflowResponseDto>(), response.headers)
        else -> WorkflowsClient.CreateWorkflowResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return WorkflowsClient.CreateWorkflowResponseUnknownFailure(500)
    }
  }

  override suspend fun getWorkflowTriggers(): WorkflowsClient.GetWorkflowTriggersResponse {
    try {
      val response = configuration.client.`get`("workflows/triggers") {
      }
      return when (response.status.value) {
        200 -> WorkflowsClient.GetWorkflowTriggersResponseSuccess(response.body<List<WorkflowTriggerResponseDto>>(), response.headers)
        else -> WorkflowsClient.GetWorkflowTriggersResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return WorkflowsClient.GetWorkflowTriggersResponseUnknownFailure(500)
    }
  }

  override suspend fun getWorkflow(id: String): WorkflowsClient.GetWorkflowResponse {
    try {
      val response = configuration.client.`get`("workflows/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> WorkflowsClient.GetWorkflowResponseSuccess(response.body<WorkflowResponseDto>(), response.headers)
        else -> WorkflowsClient.GetWorkflowResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return WorkflowsClient.GetWorkflowResponseUnknownFailure(500)
    }
  }

  override suspend fun updateWorkflow(request: WorkflowUpdateDto, id: String): WorkflowsClient.UpdateWorkflowResponse {
    try {
      val response = configuration.client.put("workflows/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> WorkflowsClient.UpdateWorkflowResponseSuccess(response.body<WorkflowResponseDto>(), response.headers)
        else -> WorkflowsClient.UpdateWorkflowResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return WorkflowsClient.UpdateWorkflowResponseUnknownFailure(500)
    }
  }

  override suspend fun deleteWorkflow(id: String): WorkflowsClient.DeleteWorkflowResponse {
    try {
      val response = configuration.client.delete("workflows/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> WorkflowsClient.DeleteWorkflowResponseSuccess(response.headers)
        else -> WorkflowsClient.DeleteWorkflowResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return WorkflowsClient.DeleteWorkflowResponseUnknownFailure(500)
    }
  }

  override suspend fun getWorkflowLogs(
    id: String,
    before: String?,
    limit: Long?,
    result: WorkflowResult?,
  ): WorkflowsClient.GetWorkflowLogsResponse {
    try {
      val response = configuration.client.`get`("workflows/{id}/logs".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        url {
          if (before != null) {
            parameters.append("before", before)
          }
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (result != null) {
            parameters.append("result", result.serialName())
          }
        }
      }
      return when (response.status.value) {
        200 -> WorkflowsClient.GetWorkflowLogsResponseSuccess(response.body<List<WorkflowLogEntryDto>>(), response.headers)
        else -> WorkflowsClient.GetWorkflowLogsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return WorkflowsClient.GetWorkflowLogsResponseUnknownFailure(500)
    }
  }

  override suspend fun getWorkflowForShare(id: String): WorkflowsClient.GetWorkflowForShareResponse {
    try {
      val response = configuration.client.`get`("workflows/{id}/share".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> WorkflowsClient.GetWorkflowForShareResponseSuccess(response.body<WorkflowShareResponseDto>(), response.headers)
        else -> WorkflowsClient.GetWorkflowForShareResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return WorkflowsClient.GetWorkflowForShareResponseUnknownFailure(500)
    }
  }
}
