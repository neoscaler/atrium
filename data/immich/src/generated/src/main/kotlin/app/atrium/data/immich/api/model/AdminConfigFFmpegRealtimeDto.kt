package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigFFmpegRealtimeDto(
  public val enabled: Boolean,
  public val resolutions: List<Long>,
  public val videoCodecs: List<VideoCodec>,
)
