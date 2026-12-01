package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigImageDto(
  public val colorspace: Colorspace,
  public val extractEmbedded: Boolean,
  public val fullsize: AdminConfigGeneratedFullsizeImageDto,
  public val preview: AdminConfigGeneratedImageDto,
  public val thumbnail: AdminConfigGeneratedImageDto,
)
