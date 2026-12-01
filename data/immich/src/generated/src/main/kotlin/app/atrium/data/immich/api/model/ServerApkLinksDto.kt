package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class ServerApkLinksDto(
  public val arm64v8a: String,
  public val armeabiv7a: String,
  public val universal: String,
  @SerialName("x86_64")
  public val x8664: String,
)
