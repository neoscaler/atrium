package app.atrium.`data`.immich.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class LogLevel {
  @SerialName("verbose")
  VERBOSE,
  @SerialName("debug")
  DEBUG,
  @SerialName("log")
  LOG,
  @SerialName("warn")
  WARN,
  @SerialName("error")
  ERROR,
  @SerialName("fatal")
  FATAL,
  ;

  public fun serialName(): String = LogLevel.serializer().descriptor.getElementName(this.ordinal)
}
