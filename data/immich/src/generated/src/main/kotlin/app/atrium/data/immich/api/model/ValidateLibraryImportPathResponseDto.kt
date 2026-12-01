package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ValidateLibraryImportPathResponseDto(
  public val importPath: String,
  public val isValid: Boolean,
  public val message: String? = null,
)
