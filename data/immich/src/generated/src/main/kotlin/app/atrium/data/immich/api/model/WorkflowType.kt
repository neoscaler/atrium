package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class WorkflowType {
  @SerialName("AssetV1")
  ASSET_V1,
  ;

  public fun serialName(): String = WorkflowType.serializer().descriptor.getElementName(this.ordinal)
}
