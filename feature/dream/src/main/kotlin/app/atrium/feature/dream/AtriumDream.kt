package app.atrium.feature.dream

import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.service.dreams.DreamService
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.media3.exoplayer.ExoPlayer
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import app.atrium.core.common.AppDispatchers
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.designsystem.AtriumWindowBackground
import app.atrium.core.designsystem.LocalWindowWidthSizeClass
import app.atrium.core.designsystem.widthSizeClassOf
import app.atrium.core.media.ImmichMediaFactory
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.ImmichRepository
import app.atrium.domain.LocationRepository
import app.atrium.domain.WeatherRepository
import app.atrium.feature.player.AssetFeed
import app.atrium.feature.player.PlayerScreen
import app.atrium.feature.player.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Nativer Android-Bildschirmschoner (DreamService). Hostet denselben Player
 * wie der App-Modus. Compose bekommt eigene Lifecycle/ViewModel/SavedState-Owner
 * via CompositionLocalProvider (Service hat keine Activity-ViewTree-Owner).
 * Aktivierung: Android-Einstellungen → Display → Bildschirmschoner → Atrium.
 */
@AndroidEntryPoint
class AtriumDream : DreamService() {

    @Inject
    lateinit var mediaFactory: ImmichMediaFactory

    @Inject
    lateinit var exoPlayer: ExoPlayer

    @Inject
    lateinit var feed: AssetFeed

    @Inject
    lateinit var repository: ImmichRepository

    @Inject
    lateinit var settingsRepository: AppSettingsRepository

    @Inject
    lateinit var weatherRepository: WeatherRepository

    @Inject
    lateinit var locationRepository: LocationRepository

    @Inject
    lateinit var dispatchers: AppDispatchers

    // Hilt verbietet ViewModel-Injection; manuell aus @Inject-Constructor bauen.
    private val playerViewModel: PlayerViewModel by lazy {
        PlayerViewModel(feed, repository, settingsRepository, weatherRepository, locationRepository, dispatchers)
    }

    private lateinit var owner: DreamOwner

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // Interaktiv, sonst beendet das System den Dream beim ersten Touch
        // (dispatchTouchEvent → wakeUp) und der Player sieht keine Wischgeste.
        setInteractive(true)
        setFullscreen(true)
        window?.setBackgroundDrawable(ColorDrawable(AtriumWindowBackground.DARK))

        owner = DreamOwner()
        owner.onCreate()

        val composeView = ComposeView(this).apply {
            // Compose resolves its recomposer and owners from the ViewTree before the
            // first composition, so composition locals alone are too late.
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
        }
        composeView.setContent {
            CompositionLocalProvider(
                LocalWindowWidthSizeClass provides widthSizeClassOf(resources.configuration),
            ) {
                AtriumTheme(darkTheme = true) {
                    PlayerScreen(
                        onOpenSettings = {
                            startActivity(
                                Intent(Intent.ACTION_MAIN)
                                    .addCategory(Intent.CATEGORY_LAUNCHER)
                                    .setPackage(packageName)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        },
                        imageLoader = mediaFactory.imageLoader,
                        exoPlayer = exoPlayer,
                        viewModel = playerViewModel,
                    )
                }
            }
        }
        setContentView(composeView)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        owner.onStartResume()
    }

    override fun onDreamingStopped() {
        owner.onPauseStop()
        super.onDreamingStopped()
    }

    override fun onDetachedFromWindow() {
        owner.onDestroy()
        super.onDetachedFromWindow()
    }
}
