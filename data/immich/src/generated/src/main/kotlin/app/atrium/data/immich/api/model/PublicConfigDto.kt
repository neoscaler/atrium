package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class PublicConfigDto(
  public val ffmpeg: PublicConfigFFmpegDto,
  public val map: PublicConfigMapDto,
  public val oauth: PublicConfigOAuthDto,
  public val passkey: PublicConfigPasskeyDto,
  public val passwordLogin: PublicConfigPasswordLoginDto,
  public val server: PublicConfigServerDto,
)
