package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class JobCreateDto(
  public val name: ManualJobName,
)
