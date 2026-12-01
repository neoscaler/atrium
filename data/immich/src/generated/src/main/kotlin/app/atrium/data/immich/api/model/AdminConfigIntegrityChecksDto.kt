package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigIntegrityChecksDto(
  public val checksumFiles: AdminConfigIntegrityChecksumJobDto,
  public val missingFiles: AdminConfigIntegrityJobDto,
  public val untrackedFiles: AdminConfigIntegrityJobDto,
)
