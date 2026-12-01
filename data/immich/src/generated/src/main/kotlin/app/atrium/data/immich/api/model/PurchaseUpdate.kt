package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PurchaseUpdate(
  public val hideBuyButtonUntil: String? = null,
  public val showSupportBadge: Boolean? = null,
)
