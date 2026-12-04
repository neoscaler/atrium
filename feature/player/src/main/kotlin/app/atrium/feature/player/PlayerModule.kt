package app.atrium.feature.player

import android.content.Context
import androidx.media3.common.Player
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import app.atrium.core.media.ImmichMediaFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PlayerModule {

    // Process-scoped player shared by the activity and the dream service:
    // neither host may release it.
    @Provides
    @Singleton
    fun exoPlayer(
        @ApplicationContext context: Context,
        mediaFactory: ImmichMediaFactory,
    ): ExoPlayer {
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(5_000, 15_000, 2_500, 2_500)
            .build()
        return ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(mediaFactory.httpDataSourceFactory))
            .setLoadControl(loadControl)
            .build()
            .apply {
                volume = 0f // Display ohne Ton
                repeatMode = Player.REPEAT_MODE_OFF
            }
    }
}
