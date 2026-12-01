package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class SyncStreamDto(
  public val reset: Boolean? = null,
  public val types: List<SyncRequestType>,
)
