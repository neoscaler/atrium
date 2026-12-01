package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class UserConfigDto(
  public val ffmpeg: UserConfigFFmpegDto,
  public val image: UserConfigImageDto,
  public val machineLearning: UserConfigMachineLearningDto,
  public val map: UserConfigMapDto,
  public val notifications: UserConfigNotificationsDto,
  public val oauth: UserConfigOAuthDto,
  public val passkey: UserConfigPasskeyDto,
  public val passwordLogin: UserConfigPasswordLoginDto,
  public val reverseGeocoding: UserConfigReverseGeocodingDto,
  public val server: UserConfigServerDto,
  public val trash: UserConfigTrashDto,
  public val user: UserConfigUserDto,
)
