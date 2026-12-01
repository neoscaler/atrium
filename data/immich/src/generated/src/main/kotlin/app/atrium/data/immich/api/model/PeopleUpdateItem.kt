package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PeopleUpdateItem(
  public val birthDate: String? = null,
  public val color: String? = null,
  public val featureFaceAssetId: String? = null,
  public val id: String,
  public val isFavorite: Boolean? = null,
  public val isHidden: Boolean? = null,
  public val name: String? = null,
  public val userId: String? = null,
)
