package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PinCodeChangeDto(
  public val newPinCode: String,
  public val password: String? = null,
  public val pinCode: String? = null,
)
