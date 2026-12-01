package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ServerVersionHistoryResponseDto(
  public val createdAt: String,
  public val id: String,
  public val version: String,
)
