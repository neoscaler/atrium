package app.atrium.`data`.immich.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class TimeBucketsResponseDto(
  public val count: Long,
  public val timeBucket: String,
)
