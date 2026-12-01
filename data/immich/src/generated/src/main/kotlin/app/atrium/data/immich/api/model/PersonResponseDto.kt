package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class PersonResponseDto(
  public val birthDate: String? = null,
  public val color: String? = null,
  public val id: String,
  public val isFavorite: Boolean? = null,
  public val isHidden: Boolean,
  public val name: String? = null,
  public val otherPeople: List<PersonOtherResponseDto>,
  public val sharedBy: List<PeopleUserResponseDto>,
  public val sharedWith: List<PeopleUserResponseDto>,
  public val thumbnailPath: String? = null,
  public val updatedAt: String? = null,
)
