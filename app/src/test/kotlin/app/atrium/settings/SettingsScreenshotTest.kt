package app.atrium.settings

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.app.ActivityOptionsCompat
import app.atrium.core.common.AppDispatchers
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.model.AppSettings
import app.atrium.core.model.DisplaySource
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.ServerConfig
import app.atrium.demo.FakeImmichRepository
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.SecureConfigRepository
import app.atrium.feature.settings.SettingsScreen
import app.atrium.feature.settings.SettingsViewModel
import app.cash.paparazzi.Paparazzi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

/**
 * Headless screenshots of the media settings section (no emulator, no Immich).
 * Run: ./gradlew :app:recordPaparazziDebug --tests "app.atrium.settings.SettingsScreenshotTest"
 */
class SettingsScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi()

    private class FakeSettingsRepository(initial: AppSettings) : AppSettingsRepository {
        private val flow = MutableStateFlow(initial)
        override val settings: Flow<AppSettings> = flow
        override suspend fun update(transform: (AppSettings) -> AppSettings) {
            flow.value = transform(flow.value)
        }
    }

    private class FakeConfigRepository(private val config: ServerConfig?) : SecureConfigRepository {
        override val serverConfig = MutableStateFlow(config)
        override suspend fun save(config: ServerConfig) {}
        override suspend fun clear() {}
    }

    private fun makeViewModel(settings: AppSettings): SettingsViewModel {
        val viewModel = SettingsViewModel(
            settingsRepository = FakeSettingsRepository(settings),
            immichRepository = FakeImmichRepository(),
            configRepository = FakeConfigRepository(ServerConfig("https://immich.home.lan:2283", "demo-key")),
            dispatchers = AppDispatchers(),
        )
        viewModel.setState { it.copy(settings = settings) }
        return viewModel
    }

    /** Deterministic state injection — catalog loading races are irrelevant for the snapshot. */
    private fun SettingsViewModel.setState(transform: (SettingsViewModel.UiState) -> SettingsViewModel.UiState) {
        val field = SettingsViewModel::class.java.getDeclaredField("_state").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val flow = field.get(this) as MutableStateFlow<SettingsViewModel.UiState>
        flow.value = transform(flow.value)
    }

    private val registryOwner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?,
            ) = Unit
        }
    }

    private fun render(viewModel: SettingsViewModel): @Composable () -> Unit = {
        CompositionLocalProvider(LocalActivityResultRegistryOwner provides registryOwner) {
            AtriumTheme {
                SettingsScreen(onClose = {}, viewModel = viewModel)
            }
        }
    }

    @Test
    fun `media section states`() {
        paparazzi.snapshot(name = "settings_01_media_all") {
            render(
                makeViewModel(
                    AppSettings(sources = DisplaySource.entries.toSet(), memoryTypes = setOf(MemoryKind.ON_THIS_DAY)),
                ),
            )()
        }

        paparazzi.snapshot(name = "settings_02_media_selection") {
            render(
                makeViewModel(
                    AppSettings(
                        sources = setOf(DisplaySource.FAVORITES, DisplaySource.MEMORIES),
                        albumIds = setOf("demo-album-alpen"),
                        personIds = setOf("demo-person-1"),
                        memoryTypes = setOf(MemoryKind.ON_THIS_DAY, MemoryKind.BIRTHDAY),
                    ),
                ),
            )()
        }
    }
}
