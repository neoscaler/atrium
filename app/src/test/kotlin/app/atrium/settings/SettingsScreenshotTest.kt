package app.atrium.settings

import android.content.Context
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.atrium.testing.snapStable
import androidx.core.app.ActivityOptionsCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.atrium.core.common.AppDispatchers
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.designsystem.LocalWindowWidthSizeClass
import app.atrium.core.designsystem.widthSizeClassOf
import app.atrium.core.model.AppSettings
import app.atrium.core.model.CalendarEvent
import app.atrium.core.model.CalendarRef
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.ServerConfig
import app.atrium.core.model.VideoMix
import app.atrium.demo.FakeImmichRepository
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.CalendarRepository
import app.atrium.domain.SecureConfigRepository
import app.atrium.feature.settings.SettingsScreen
import app.atrium.feature.settings.SettingsViewModel
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Headless screenshots of the media settings section (no emulator, no Immich).
 * Run: ./gradlew :app:recordRoborazziDebug  → PNGs in app/src/test/screenshots/
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = RobolectricDeviceQualifiers.Pixel5)
class SettingsScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val content = mutableStateOf<@Composable () -> Unit>({})
    private val contentKey = mutableIntStateOf(0)

    @Before
    fun setUp() {
        // Frozen clock: an infinite animation (spinner) would otherwise block the capture.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            key(contentKey.intValue) { content.value() }
        }
    }

    private fun snap(path: String, block: @Composable () -> Unit) {
        content.value = block
        contentKey.intValue++
        composeRule.waitForIdle()
        composeRule.snapStable(path)
    }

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

    private val demoCalendars = listOf(
        CalendarRef(id = 1L, displayName = "Family", accountName = "demo@atrium.local"),
        CalendarRef(id = 2L, displayName = "Work", accountName = "demo@atrium.local"),
        CalendarRef(id = 3L, displayName = "Holidays", accountName = "caldav@atrium.local"),
    )

    private fun makeViewModel(settings: AppSettings): SettingsViewModel {
        val viewModel = SettingsViewModel(
            settingsRepository = FakeSettingsRepository(settings),
            immichRepository = FakeImmichRepository(ApplicationProvider.getApplicationContext<Context>()),
            configRepository = FakeConfigRepository(ServerConfig("https://immich.home.lan:2283", "demo-key")),
            calendarRepository = object : CalendarRepository {
                override suspend fun calendars(): List<CalendarRef> = demoCalendars
                override suspend fun upcoming(
                    from: Instant,
                    to: Instant,
                    calendarIds: Set<Long>,
                ): Result<List<CalendarEvent>> = Result.success(emptyList())
            },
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

    private fun render(viewModel: SettingsViewModel, darkTheme: Boolean = false): @Composable () -> Unit = {
        CompositionLocalProvider(LocalActivityResultRegistryOwner provides registryOwner) {
            AtriumTheme(darkTheme = darkTheme) {
                // Wie im Host: die Breitenklasse kommt von oben, nicht von der Karte.
                CompositionLocalProvider(
                    LocalWindowWidthSizeClass provides widthSizeClassOf(LocalConfiguration.current),
                ) {
                    SettingsScreen(onClose = {}, viewModel = viewModel)
                }
            }
        }
    }

    @Test
    @Config(qualifiers = "w1920dp-h1440dp-xlarge-mdpi")
    fun `tablet layout`() {
        snap("settings/tablet_01_two_columns.png") {
            render(makeViewModel(AppSettings(memoryTypes = setOf(MemoryKind.ON_THIS_DAY))))()
        }
    }

    @Test
    fun `media section states`() {
        snap("settings/settings_01_media_all.png") {
            render(makeViewModel(AppSettings()))()
        }

        snap("settings/settings_02_media_filtered.png") {
            render(
                makeViewModel(
                    AppSettings(
                        albumIds = setOf("demo-album-alpen"),
                        takenFromYear = 2008,
                        memoryTypes = setOf(MemoryKind.ON_THIS_DAY, MemoryKind.BIRTHDAY),
                    ),
                ),
            )()
        }

        snap("settings/settings_03_media_cutoff.png") {
            render(
                makeViewModel(
                    AppSettings(
                        takenFromYear = 2008,
                        memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
                    ),
                ),
            )()
        }
    }

    @Test
    fun `mix page`() {
        snap("settings/settings_04_settings_state.png") {
            render(
                makeViewModel(
                    AppSettings(
                        takenFromYear = 2008,
                        videoMix = VideoMix.ONLY,
                        memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
                    ),
                ),
            )()
        }
        composeRule.onNodeWithText("Mix", substring = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.snapStable("settings/settings_04_mix.png")
    }

    @Test
    fun `exclusions page`() {
        snap("settings/settings_06_settings_state.png") {
            render(
                makeViewModel(
                    AppSettings(
                        takenFromYear = 2010,
                        minRating = 4,
                        excludedAlbumIds = setOf("demo-album-alpen"),
                        excludedTagIds = setOf("demo-tag-urlaub"),
                    ),
                ),
            )()
        }
        composeRule.onNodeWithText("Exclusions", substring = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.snapStable("settings/settings_06_exclusions.png")
    }

    @Test
    @Config(qualifiers = "w1920dp-h1440dp-xlarge-mdpi")
    fun `night settings`() {
        snap("settings/settings_07_night.png") {
            render(
                makeViewModel(
                    AppSettings(
                        sleepWindowEnabled = true,
                        sleepStartMinute = 22 * 60,
                        sleepEndMinute = 7 * 60,
                        burnInProtectionEnabled = true,
                    ),
                ),
            )()
        }
    }

    @Test
    @Config(qualifiers = "w1920dp-h1440dp-xlarge-mdpi")
    fun `dark theme`() {
        val settings = AppSettings(
            takenFromYear = 2010,
            minRating = 4,
            excludedAlbumIds = setOf("demo-album-alpen"),
            sleepWindowEnabled = true,
        )
        snap("settings/settings_08_dark_tablet.png") {
            render(makeViewModel(settings), darkTheme = true)()
        }

        composeRule.onNodeWithText("Exclusions", substring = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.snapStable("settings/settings_08_dark_exclusions.png")

        snap("settings/settings_08_dark_settings_state.png") {
            render(makeViewModel(settings), darkTheme = true)()
        }
        composeRule.onNodeWithText("Mix", substring = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.snapStable("settings/settings_08_dark_mix.png")
    }

    @Test
    fun `source picker`() {
        snap("settings/settings_05_settings_state.png") {
            render(
                makeViewModel(
                    AppSettings(albumIds = setOf("demo-album-alpen", "demo-album-staedte")),
                ),
            )()
        }
        composeRule.onNodeWithText("Change", substring = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.snapStable("settings/settings_05_source_picker.png")
    }

    @Test
    @Config(qualifiers = "w1920dp-h1440dp-xlarge-mdpi")
    fun `calendar page`() {
        snap("settings/settings_09_calendar_state.png") {
            render(
                makeViewModel(
                    AppSettings(
                        showCalendar = true,
                        calendarIds = setOf(1L),
                        calendarMaxEvents = 2,
                        calendarHideTitles = true,
                    ),
                ),
            )()
        }
        composeRule.onNodeWithText("Show upcoming events", substring = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.snapStable("settings/settings_09_calendar_page.png")
    }
}
