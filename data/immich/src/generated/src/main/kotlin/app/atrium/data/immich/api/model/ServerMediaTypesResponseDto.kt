package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class ServerMediaTypesResponseDto(
  public val image: List<String>,
  public val sidecar: List<String>,
  public val video: List<String>,
)
