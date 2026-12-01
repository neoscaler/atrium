package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class PeopleUsersUpsertDto(
  public val personIds: List<String>? = null,
  public val role: PersonUserRole,
  public val sharedWithIds: List<String>,
  public val type: PeopleUsersUpsertType? = null,
)
