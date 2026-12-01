package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class UserConfigImageDto(
  public val fullsize: UserConfigGeneratedFullsizeImageDto,
  public val preview: UserConfigGeneratedImageDto,
  public val thumbnail: UserConfigGeneratedImageDto,
)
