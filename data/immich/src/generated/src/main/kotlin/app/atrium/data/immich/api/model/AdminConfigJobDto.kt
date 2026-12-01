package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigJobDto(
  public val backgroundTask: AdminConfigJobSettingsDto,
  public val editor: AdminConfigJobSettingsDto,
  public val faceDetection: AdminConfigJobSettingsDto,
  public val integrityCheck: AdminConfigJobSettingsDto,
  public val library: AdminConfigJobSettingsDto,
  public val metadataExtraction: AdminConfigJobSettingsDto,
  public val migration: AdminConfigJobSettingsDto,
  public val notifications: AdminConfigJobSettingsDto,
  public val ocr: AdminConfigJobSettingsDto,
  public val search: AdminConfigJobSettingsDto,
  public val sidecar: AdminConfigJobSettingsDto,
  public val smartSearch: AdminConfigJobSettingsDto,
  public val thumbnailGeneration: AdminConfigJobSettingsDto,
  public val videoConversion: AdminConfigJobSettingsDto,
  public val workflow: AdminConfigJobSettingsDto,
)
