package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PersonOtherResponseDto(
  public val birthDate: String? = null,
  public val name: String? = null,
  public val role: PersonUserRole,
  public val sharedById: String,
)
