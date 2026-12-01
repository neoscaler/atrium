package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class MaintenanceAction {
  @SerialName("start")
  START,
  @SerialName("end")
  END,
  @SerialName("select_database_restore")
  SELECT_DATABASE_RESTORE,
  @SerialName("restore_database")
  RESTORE_DATABASE,
  @SerialName("rollback")
  ROLLBACK,
  ;

  public fun serialName(): String = MaintenanceAction.serializer().descriptor.getElementName(this.ordinal)
}
