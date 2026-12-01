package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class QueuesResponseLegacyDto(
  public val backgroundTask: QueueResponseLegacyDto,
  public val backupDatabase: QueueResponseLegacyDto,
  public val duplicateDetection: QueueResponseLegacyDto,
  public val editor: QueueResponseLegacyDto,
  public val faceDetection: QueueResponseLegacyDto,
  public val facialRecognition: QueueResponseLegacyDto,
  public val integrityCheck: QueueResponseLegacyDto,
  public val library: QueueResponseLegacyDto,
  public val metadataExtraction: QueueResponseLegacyDto,
  public val migration: QueueResponseLegacyDto,
  public val notifications: QueueResponseLegacyDto,
  public val ocr: QueueResponseLegacyDto,
  public val search: QueueResponseLegacyDto,
  public val sidecar: QueueResponseLegacyDto,
  public val smartSearch: QueueResponseLegacyDto,
  public val storageTemplateMigration: QueueResponseLegacyDto,
  public val thumbnailGeneration: QueueResponseLegacyDto,
  public val videoConversion: QueueResponseLegacyDto,
  public val workflow: QueueResponseLegacyDto,
)
