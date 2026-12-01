package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigMetadataDto(
  public val faces: AdminConfigFacesDto,
)
