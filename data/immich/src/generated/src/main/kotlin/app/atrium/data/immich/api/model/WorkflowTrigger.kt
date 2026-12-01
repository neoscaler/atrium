package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class WorkflowTrigger {
  @SerialName("AssetCreate")
  ASSET_CREATE,
  @SerialName("AssetMetadataExtraction")
  ASSET_METADATA_EXTRACTION,
  @SerialName("AssetOcrExtraction")
  ASSET_OCR_EXTRACTION,
  @SerialName("AssetTagged")
  ASSET_TAGGED,
  ;

  public fun serialName(): String = WorkflowTrigger.serializer().descriptor.getElementName(this.ordinal)
}
