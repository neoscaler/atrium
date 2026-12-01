package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class BulkIdResponseDto(
  public val error: BulkIdErrorReason? = null,
  public val errorMessage: String? = null,
  public val id: String,
  public val success: Boolean,
)
