package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class SearchResponseDto(
  public val albums: SearchAlbumResponseDto,
  public val assets: SearchAssetResponseDto,
)
