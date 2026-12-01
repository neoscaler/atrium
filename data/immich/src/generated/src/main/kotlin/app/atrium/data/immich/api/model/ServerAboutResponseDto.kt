package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ServerAboutResponseDto(
  public val build: String? = null,
  public val buildImage: String? = null,
  public val buildImageUrl: String? = null,
  public val buildUrl: String? = null,
  public val exiftool: String? = null,
  public val ffmpeg: String? = null,
  public val imagemagick: String? = null,
  public val libvips: String? = null,
  public val licensed: Boolean,
  public val nodejs: String? = null,
  public val repository: String? = null,
  public val repositoryUrl: String? = null,
  public val sourceCommit: String? = null,
  public val sourceRef: String? = null,
  public val sourceUrl: String? = null,
  public val thirdPartyBugFeatureUrl: String? = null,
  public val thirdPartyDocumentationUrl: String? = null,
  public val thirdPartySourceUrl: String? = null,
  public val thirdPartySupportUrl: String? = null,
  public val version: String,
  public val versionUrl: String,
)
