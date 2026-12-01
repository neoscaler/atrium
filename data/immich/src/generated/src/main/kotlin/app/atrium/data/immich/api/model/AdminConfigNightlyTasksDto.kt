package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigNightlyTasksDto(
  public val clusterNewFaces: Boolean,
  public val databaseCleanup: Boolean,
  public val generateMemories: Boolean,
  public val missingThumbnails: Boolean,
  public val startTime: String,
  public val syncQuotaUsage: Boolean,
)
