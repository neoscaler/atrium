package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class ManualJobName {
  @SerialName("person-cleanup")
  PERSON_CLEANUP,
  @SerialName("tag-cleanup")
  TAG_CLEANUP,
  @SerialName("user-cleanup")
  USER_CLEANUP,
  @SerialName("memory-cleanup")
  MEMORY_CLEANUP,
  @SerialName("memory-create")
  MEMORY_CREATE,
  @SerialName("backup-database")
  BACKUP_DATABASE,
  @SerialName("integrity-missing-files")
  INTEGRITY_MISSING_FILES,
  @SerialName("integrity-untracked-files")
  INTEGRITY_UNTRACKED_FILES,
  @SerialName("integrity-checksum-mismatch")
  INTEGRITY_CHECKSUM_MISMATCH,
  @SerialName("integrity-missing-files-refresh")
  INTEGRITY_MISSING_FILES_REFRESH,
  @SerialName("integrity-untracked-files-refresh")
  INTEGRITY_UNTRACKED_FILES_REFRESH,
  @SerialName("integrity-checksum-mismatch-refresh")
  INTEGRITY_CHECKSUM_MISMATCH_REFRESH,
  @SerialName("integrity-missing-files-delete-all")
  INTEGRITY_MISSING_FILES_DELETE_ALL,
  @SerialName("integrity-untracked-files-delete-all")
  INTEGRITY_UNTRACKED_FILES_DELETE_ALL,
  @SerialName("integrity-checksum-mismatch-delete-all")
  INTEGRITY_CHECKSUM_MISMATCH_DELETE_ALL,
  ;

  public fun serialName(): String = ManualJobName.serializer().descriptor.getElementName(this.ordinal)
}
