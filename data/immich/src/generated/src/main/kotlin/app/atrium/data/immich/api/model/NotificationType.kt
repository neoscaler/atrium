package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class NotificationType {
  @SerialName("JobFailed")
  JOB_FAILED,
  @SerialName("BackupFailed")
  BACKUP_FAILED,
  @SerialName("SystemMessage")
  SYSTEM_MESSAGE,
  @SerialName("AlbumInvite")
  ALBUM_INVITE,
  @SerialName("AlbumUpdate")
  ALBUM_UPDATE,
  @SerialName("ClusterGroupRequest")
  CLUSTER_GROUP_REQUEST,
  @SerialName("Custom")
  CUSTOM,
  ;

  public fun serialName(): String = NotificationType.serializer().descriptor.getElementName(this.ordinal)
}
