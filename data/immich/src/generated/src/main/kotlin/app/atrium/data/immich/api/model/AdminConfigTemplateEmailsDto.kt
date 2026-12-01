package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigTemplateEmailsDto(
  public val albumInviteTemplate: String,
  public val albumUpdateTemplate: String,
  public val welcomeTemplate: String,
)
