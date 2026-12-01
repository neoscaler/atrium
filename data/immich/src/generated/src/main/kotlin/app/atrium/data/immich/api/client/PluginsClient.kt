package app.atrium.`data`.immich.api.client

import app.atrium.`data`.immich.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import app.atrium.`data`.immich.api.model.PluginMethodResponseDto
import app.atrium.`data`.immich.api.model.PluginResponseDto
import app.atrium.`data`.immich.api.model.PluginTemplateResponseDto
import app.atrium.`data`.immich.api.model.WorkflowTrigger
import app.atrium.`data`.immich.api.model.WorkflowType
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import io.ktor.http.encodeURLPathPart
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface PluginsClient {
  /**
   * List all plugins
   */
  public suspend fun searchPlugins(
    description: String? = null,
    enabled: Boolean? = null,
    id: String? = null,
    name: String? = null,
    title: String? = null,
    version: String? = null,
  ): SearchPluginsResponse

  /**
   * Retrieve plugin methods
   */
  public suspend fun searchPluginMethods(
    description: String? = null,
    enabled: Boolean? = null,
    id: String? = null,
    name: String? = null,
    pluginName: String? = null,
    pluginVersion: String? = null,
    title: String? = null,
    trigger: WorkflowTrigger? = null,
    type: WorkflowType? = null,
  ): SearchPluginMethodsResponse

  /**
   * Retrieve workflow templates
   */
  public suspend fun searchPluginTemplates(): SearchPluginTemplatesResponse

  /**
   * Retrieve a plugin
   */
  public suspend fun getPlugin(id: String): GetPluginResponse

  @Serializable
  public sealed class SearchPluginsResponse : OperationResponse<List<PluginResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchPluginsResponseSuccess(
    override val body: List<PluginResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPluginsResponse(),
      OperationResponseSuccess<List<PluginResponseDto>>

  @Serializable
  public data class SearchPluginsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPluginsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SearchPluginMethodsResponse : OperationResponse<List<PluginMethodResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchPluginMethodsResponseSuccess(
    override val body: List<PluginMethodResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPluginMethodsResponse(),
      OperationResponseSuccess<List<PluginMethodResponseDto>>

  @Serializable
  public data class SearchPluginMethodsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPluginMethodsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SearchPluginTemplatesResponse : OperationResponse<List<PluginTemplateResponseDto>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchPluginTemplatesResponseSuccess(
    override val body: List<PluginTemplateResponseDto>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPluginTemplatesResponse(),
      OperationResponseSuccess<List<PluginTemplateResponseDto>>

  @Serializable
  public data class SearchPluginTemplatesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchPluginTemplatesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPluginResponse : OperationResponse<PluginResponseDto> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPluginResponseSuccess(
    override val body: PluginResponseDto,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPluginResponse(),
      OperationResponseSuccess<PluginResponseDto>

  @Serializable
  public data class GetPluginResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPluginResponse(),
      OperationResponseUnknownFailure
}

public fun PluginsClient(configuration: ClientConfiguration = defaultClientConfiguration): PluginsClient = DefaultPluginsClient(configuration)

public class DefaultPluginsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PluginsClient {
  override suspend fun searchPlugins(
    description: String?,
    enabled: Boolean?,
    id: String?,
    name: String?,
    title: String?,
    version: String?,
  ): PluginsClient.SearchPluginsResponse {
    try {
      val response = configuration.client.`get`("plugins") {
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
          if (name != null) {
            parameters.append("name", name)
          }
          if (title != null) {
            parameters.append("title", title)
          }
          if (version != null) {
            parameters.append("version", version)
          }
        }
      }
      return when (response.status.value) {
        200 -> PluginsClient.SearchPluginsResponseSuccess(response.body<List<PluginResponseDto>>(), response.headers)
        else -> PluginsClient.SearchPluginsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PluginsClient.SearchPluginsResponseUnknownFailure(500)
    }
  }

  override suspend fun searchPluginMethods(
    description: String?,
    enabled: Boolean?,
    id: String?,
    name: String?,
    pluginName: String?,
    pluginVersion: String?,
    title: String?,
    trigger: WorkflowTrigger?,
    type: WorkflowType?,
  ): PluginsClient.SearchPluginMethodsResponse {
    try {
      val response = configuration.client.`get`("plugins/methods") {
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
          if (name != null) {
            parameters.append("name", name)
          }
          if (pluginName != null) {
            parameters.append("pluginName", pluginName)
          }
          if (pluginVersion != null) {
            parameters.append("pluginVersion", pluginVersion)
          }
          if (title != null) {
            parameters.append("title", title)
          }
          if (trigger != null) {
            parameters.append("trigger", trigger.serialName())
          }
          if (type != null) {
            parameters.append("type", type.serialName())
          }
        }
      }
      return when (response.status.value) {
        200 -> PluginsClient.SearchPluginMethodsResponseSuccess(response.body<List<PluginMethodResponseDto>>(), response.headers)
        else -> PluginsClient.SearchPluginMethodsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PluginsClient.SearchPluginMethodsResponseUnknownFailure(500)
    }
  }

  override suspend fun searchPluginTemplates(): PluginsClient.SearchPluginTemplatesResponse {
    try {
      val response = configuration.client.`get`("plugins/templates") {
      }
      return when (response.status.value) {
        200 -> PluginsClient.SearchPluginTemplatesResponseSuccess(response.body<List<PluginTemplateResponseDto>>(), response.headers)
        else -> PluginsClient.SearchPluginTemplatesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PluginsClient.SearchPluginTemplatesResponseUnknownFailure(500)
    }
  }

  override suspend fun getPlugin(id: String): PluginsClient.GetPluginResponse {
    try {
      val response = configuration.client.`get`("plugins/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> PluginsClient.GetPluginResponseSuccess(response.body<PluginResponseDto>(), response.headers)
        else -> PluginsClient.GetPluginResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PluginsClient.GetPluginResponseUnknownFailure(500)
    }
  }
}
