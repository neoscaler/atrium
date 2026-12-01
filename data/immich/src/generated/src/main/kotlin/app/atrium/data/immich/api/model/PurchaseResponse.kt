package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PurchaseResponse(
  public val hideBuyButtonUntil: String,
  public val showSupportBadge: Boolean,
)
