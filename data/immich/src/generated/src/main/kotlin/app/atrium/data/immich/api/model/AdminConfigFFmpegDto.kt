package app.atrium.`data`.immich.api.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class AdminConfigFFmpegDto(
  public val accel: TranscodeHWAccel,
  public val accelDecode: Boolean,
  public val acceptedAudioCodecs: List<AudioCodec>,
  public val acceptedContainers: List<VideoContainer>,
  public val acceptedVideoCodecs: List<VideoCodec>,
  public val bframes: Long,
  public val cqMode: CQMode,
  public val crf: Long,
  public val gopSize: Long,
  public val maxBitrate: String,
  public val preferredHwDevice: String,
  public val preset: String,
  public val realtime: AdminConfigFFmpegRealtimeDto,
  public val refs: Long,
  public val targetAudioCodec: AudioCodec,
  public val targetResolution: String,
  public val targetVideoCodec: VideoCodec,
  public val temporalAQ: Boolean,
  public val threads: Long,
  public val tonemap: ToneMapping,
  public val transcode: TranscodePolicy,
  public val twoPass: Boolean,
)
