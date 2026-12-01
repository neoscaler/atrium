package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class UserAdminCreateDto(
  public val avatarColor: JsonElement? = null,
  public val email: String,
  public val isAdmin: Boolean? = null,
  public val name: String? = null,
  public val notify: Boolean? = null,
  public val password: String,
  public val pinCode: String? = null,
  public val quotaSizeInBytes: Long? = null,
  public val shouldChangePassword: Boolean? = null,
  public val storageLabel: String? = null,
)
