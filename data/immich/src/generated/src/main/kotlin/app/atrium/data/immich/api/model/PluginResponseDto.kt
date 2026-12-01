package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class PluginResponseDto(
  public val author: String,
  public val createdAt: String,
  public val description: String,
  public val id: String,
  public val methods: List<PluginMethodResponseDto>,
  public val name: String,
  public val title: String,
  public val updatedAt: String,
  public val version: String,
)
