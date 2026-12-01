package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class PeopleResponseDto(
  public val hasNextPage: Boolean? = null,
  public val hidden: Long,
  public val people: List<PersonResponseDto>,
  public val total: Long,
)
