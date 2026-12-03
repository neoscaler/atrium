package app.atrium.setup

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import app.atrium.testing.snapStable
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.atrium.core.common.AppDispatchers
import app.atrium.core.common.DeepLinkBus
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.model.DiscoveredServer
import app.atrium.core.model.ServerConfig
import app.atrium.core.network.ServerDiscovery
import app.atrium.core.network.ServerProbe
import app.atrium.domain.SecureConfigRepository
import app.atrium.feature.settings.SetupScreen
import app.atrium.feature.settings.SetupStep
import app.atrium.feature.settings.SetupViewModel
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Headless screenshots of the whole setup flow (no emulator, no Immich).
 * Run:  ./gradlew :app:recordRoborazziDebug  → PNGs in app/src/test/screenshots/
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = RobolectricDeviceQualifiers.Pixel5)
class SetupScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val content = mutableStateOf<@Composable () -> Unit>({})
    private val contentKey = mutableIntStateOf(0)

    @Before
    fun setUp() {
        // Frozen clock: the scanning spinner is an infinite animation and would
        // otherwise never let the capture settle.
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

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun makeViewModel(): SetupViewModel {
        val dispatchers = AppDispatchers()
        val http = HttpClient() // never called: states are driven directly below
        val configRepo = object : SecureConfigRepository {
            override val serverConfig: StateFlow<ServerConfig?> = MutableStateFlow(null)
            override suspend fun save(config: ServerConfig) {}
            override suspend fun clear() {}
        }
        return SetupViewModel(
            context = context,
            discovery = ServerDiscovery(context, http, dispatchers),
            probe = ServerProbe(http, dispatchers),
            configRepository = configRepo,
            deepLinkBus = DeepLinkBus(),
            dispatchers = dispatchers,
        )
    }

    /** Deterministic state injection — the VM's public methods only cover part of the flow. */
    private fun SetupViewModel.setState(transform: (SetupViewModel.UiState) -> SetupViewModel.UiState) {
        val field = SetupViewModel::class.java.getDeclaredField("_state").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val flow = field.get(this) as MutableStateFlow<SetupViewModel.UiState>
        flow.value = transform(flow.value)
    }

    private fun render(vm: SetupViewModel, dark: Boolean = false): @Composable () -> Unit = {
        AtriumTheme(darkTheme = dark) {
            SetupScreen(viewModel = vm, onFinished = {}, onStartDemo = {})
        }
    }

    private val demoDiscovered = listOf(
        DiscoveredServer(url = "http://192.168.1.20:2283", host = "192.168.1.20", version = "2.3.1"),
        DiscoveredServer(url = "https://immich.lan:2283", host = "immich.lan", version = "2.2.0"),
    )

    @Test
    fun `phone portrait setup steps`() {
        // 1. Server step, empty
        var vm = makeViewModel()
        snap("setup/phone_01_server_empty.png") { render(vm)() }

        // 2. Server step, URL typed
        vm = makeViewModel()
        vm.onServerUrlChange("https://immich.home.lan:2283")
        snap("setup/phone_02_server_url_filled.png") { render(vm)() }

        // 3. Server step, invalid URL -> error via real validation path
        vm = makeViewModel()
        vm.onServerUrlChange("immich.local")
        vm.nextFromServer()
        snap("setup/phone_03_server_url_error.png") { render(vm)() }

        // 4. Server step, network scan results
        vm = makeViewModel()
        vm.setState {
            it.copy(
                discovered = demoDiscovered,
                message = "2 Immich server(s) found.",
                isError = false,
            )
        }
        snap("setup/phone_04_server_discovered.png") { render(vm)() }

        // 5. Server step, scanning spinner
        vm = makeViewModel()
        vm.setState { it.copy(scanning = true) }
        snap("setup/phone_05_server_scanning.png") { render(vm)() }

        // 6. API key step
        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.API_KEY,
                serverUrl = "https://immich.home.lan:2283",
                apiKey = "a1b2c3d4e5f6g7h8i9j0",
            )
        }
        snap("setup/phone_06_api_key.png") { render(vm)() }

        // 7. API key step, empty key error via real path
        vm = makeViewModel()
        vm.setState { it.copy(step = SetupStep.API_KEY, serverUrl = "https://immich.home.lan:2283") }
        vm.nextFromApiKey()
        snap("setup/phone_07_api_key_error.png") { render(vm)() }

        // 8. Connect step
        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.CONNECT,
                serverUrl = "https://immich.home.lan:2283",
                apiKey = "a1b2c3d4e5f6g7h8i9j0",
            )
        }
        snap("setup/phone_08_connect.png") { render(vm)() }

        // 9. Connect step, validation failed
        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.CONNECT,
                serverUrl = "https://immich.home.lan:2283",
                apiKey = "a1b2c3d4e5f6g7h8i9j0",
                message = "Connection failed: API key rejected (HTTP 401)",
                isError = true,
            )
        }
        snap("setup/phone_09_connect_failed.png") { render(vm)() }

        // 10. Screensaver step after successful connect
        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.SCREENSAVER,
                serverUrl = "https://immich.home.lan:2283",
                apiKey = "a1b2c3d4e5f6g7h8i9j0",
                connectedInfo = "Immich 2.3.1 · alex@example.com",
            )
        }
        snap("setup/phone_10_screensaver.png") { render(vm)() }

        // 11. Dark theme variant of the first step
        vm = makeViewModel()
        snap("setup/phone_11_server_dark.png") { render(vm, dark = true)() }
    }

    @Test
    @Config(qualifiers = "w1920dp-h1440dp-xlarge-mdpi")
    fun `tablet landscape setup steps`() {
        var vm = makeViewModel()
        vm.setState {
            it.copy(
                serverUrl = "https://immich.home.lan:2283",
                discovered = demoDiscovered,
                message = "2 Immich server(s) found.",
            )
        }
        snap("setup/tablet_01_server_discovered.png") { render(vm)() }

        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.API_KEY,
                serverUrl = "https://immich.home.lan:2283",
                apiKey = "a1b2c3d4e5f6g7h8i9j0",
            )
        }
        snap("setup/tablet_02_api_key.png") { render(vm)() }

        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.SCREENSAVER,
                serverUrl = "https://immich.home.lan:2283",
                connectedInfo = "Immich 2.3.1 · alex@example.com",
            )
        }
        snap("setup/tablet_03_screensaver.png") { render(vm)() }

        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.API_KEY,
                serverUrl = "https://immich.home.lan:2283",
                apiKey = "a1b2c3d4e5f6g7h8i9j0",
            )
        }
        snap("setup/tablet_04_api_key_dark.png") { render(vm, dark = true)() }
    }

    @Test
    @Config(qualifiers = "w914dp-h411dp-normal-long-420dpi")
    fun `medium landscape stays single column`() {
        val vm = makeViewModel()
        vm.setState { it.copy(serverUrl = "https://immich.home.lan:2283") }
        snap("setup/medium_01_server.png") { render(vm)() }
    }
}
