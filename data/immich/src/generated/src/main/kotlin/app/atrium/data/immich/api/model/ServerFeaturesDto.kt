package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class ServerFeaturesDto(
  public val backups: Boolean,
  public val configFile: Boolean,
  public val duplicateDetection: Boolean,
  public val email: Boolean,
  public val facialRecognition: Boolean,
  public val importFaces: Boolean,
  public val map: Boolean,
  public val oauth: Boolean,
  public val oauthAutoLaunch: Boolean,
  public val ocr: Boolean,
  public val passwordLogin: Boolean,
  public val realtimeTranscoding: Boolean,
  public val reverseGeocoding: Boolean,
  public val search: Boolean,
  public val sidecar: Boolean,
  public val smartSearch: Boolean,
  public val trash: Boolean,
)
