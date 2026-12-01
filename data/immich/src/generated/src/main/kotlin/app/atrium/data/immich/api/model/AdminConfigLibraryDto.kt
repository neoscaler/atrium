package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigLibraryDto(
  public val scan: AdminConfigLibraryScanDto,
  public val watch: AdminConfigLibraryWatchDto,
)
