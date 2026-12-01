package app.atrium.`data`.immich.api.model

import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ExifResponseDto(
  public val city: String? = null,
  public val country: String? = null,
  public val dateTimeOriginal: String? = null,
  public val description: String? = null,
  public val exifImageHeight: Long? = null,
  public val exifImageWidth: Long? = null,
  public val exposureTime: String? = null,
  public val fNumber: Double? = null,
  public val fileSizeInByte: Long? = null,
  public val focalLength: Double? = null,
  public val iso: Long? = null,
  public val latitude: Double? = null,
  public val lensModel: String? = null,
  public val longitude: Double? = null,
  public val make: String? = null,
  public val model: String? = null,
  public val modifyDate: String? = null,
  public val orientation: String? = null,
  public val projectionType: String? = null,
  public val rating: Long? = null,
  public val state: String? = null,
  public val timeZone: String? = null,
)
