package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigDto(
  public val backup: AdminConfigBackupsDto,
  public val ffmpeg: AdminConfigFFmpegDto,
  public val image: AdminConfigImageDto,
  public val integrityChecks: AdminConfigIntegrityChecksDto,
  public val job: AdminConfigJobDto,
  public val library: AdminConfigLibraryDto,
  public val logging: AdminConfigLoggingDto,
  public val machineLearning: AdminConfigMachineLearningDto,
  public val map: AdminConfigMapDto,
  public val metadata: AdminConfigMetadataDto,
  public val newVersionCheck: AdminConfigNewVersionCheckDto,
  public val nightlyTasks: AdminConfigNightlyTasksDto,
  public val notifications: AdminConfigNotificationsDto,
  public val oauth: AdminConfigOAuthDto,
  public val passkey: AdminConfigPasskeyDto,
  public val passwordLogin: AdminConfigPasswordLoginDto,
  public val reverseGeocoding: AdminConfigReverseGeocodingDto,
  public val server: AdminConfigServerDto,
  public val storageTemplate: AdminConfigStorageTemplateDto,
  public val templates: AdminConfigTemplatesDto,
  public val theme: AdminConfigThemeDto,
  public val trash: AdminConfigTrashDto,
  public val user: AdminConfigUserDto,
)
