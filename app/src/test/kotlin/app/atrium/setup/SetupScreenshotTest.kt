package app.atrium.setup

import androidx.compose.runtime.Composable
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
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.Density
import com.android.resources.ScreenOrientation
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Rule
import org.junit.Test

/**
 * Headless screenshots of the whole setup flow (no emulator, no Immich) via Paparazzi.
 * Run:  ./gradlew :app:recordPaparazziDebug --tests "app.atrium.setup.SetupScreenshotTest"
 *       → PNGs in app/src/test/snapshots/
 */
class SetupScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi()

    private fun makeViewModel(): SetupViewModel {
        val dispatchers = AppDispatchers()
        val http = HttpClient() // never called: states are driven directly below
        val configRepo = object : SecureConfigRepository {
            override val serverConfig: StateFlow<ServerConfig?> = MutableStateFlow(null)
            override suspend fun save(config: ServerConfig) {}
            override suspend fun clear() {}
        }
        return SetupViewModel(
            context = paparazzi.context,
            discovery = ServerDiscovery(paparazzi.context, http, dispatchers),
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
        paparazzi.snapshot(name = "phone_01_server_empty") { render(vm)() }

        // 2. Server step, URL typed
        vm = makeViewModel()
        vm.onServerUrlChange("https://immich.home.lan:2283")
        paparazzi.snapshot(name = "phone_02_server_url_filled") { render(vm)() }

        // 3. Server step, invalid URL -> error via real validation path
        vm = makeViewModel()
        vm.onServerUrlChange("immich.local")
        vm.nextFromServer()
        paparazzi.snapshot(name = "phone_03_server_url_error") { render(vm)() }

        // 4. Server step, network scan results
        vm = makeViewModel()
        vm.setState {
            it.copy(
                discovered = demoDiscovered,
                message = "2 Immich server(s) found.",
                isError = false,
            )
        }
        paparazzi.snapshot(name = "phone_04_server_discovered") { render(vm)() }

        // 5. Server step, scanning spinner
        vm = makeViewModel()
        vm.setState { it.copy(scanning = true) }
        paparazzi.snapshot(name = "phone_05_server_scanning") { render(vm)() }

        // 6. API key step
        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.API_KEY,
                serverUrl = "https://immich.home.lan:2283",
                apiKey = "a1b2c3d4e5f6g7h8i9j0",
            )
        }
        paparazzi.snapshot(name = "phone_06_api_key") { render(vm)() }

        // 7. API key step, empty key error via real path
        vm = makeViewModel()
        vm.setState { it.copy(step = SetupStep.API_KEY, serverUrl = "https://immich.home.lan:2283") }
        vm.nextFromApiKey()
        paparazzi.snapshot(name = "phone_07_api_key_error") { render(vm)() }

        // 8. Connect step
        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.CONNECT,
                serverUrl = "https://immich.home.lan:2283",
                apiKey = "a1b2c3d4e5f6g7h8i9j0",
            )
        }
        paparazzi.snapshot(name = "phone_08_connect") { render(vm)() }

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
        paparazzi.snapshot(name = "phone_09_connect_failed") { render(vm)() }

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
        paparazzi.snapshot(name = "phone_10_screensaver") { render(vm)() }

        // 11. Dark theme variant of the first step
        vm = makeViewModel()
        paparazzi.snapshot(name = "phone_11_server_dark") { render(vm, dark = true)() }
    }

    @Test
    fun `tablet landscape setup steps`() {
        // 1920x1440dp at 160dpi → expanded width (≥840dp); pixel count kept near PIXEL (PIXEL_TABLET SIGABRTs).
        // xdpi/ydpi must be set explicitly — screenWidthDp derives from them, not from the density enum.
        paparazzi.unsafeUpdateConfig(
            deviceConfig = DeviceConfig.PIXEL.copy(
                screenWidth = 1920,
                screenHeight = 1440,
                orientation = ScreenOrientation.LANDSCAPE,
                density = Density.MEDIUM,
                xdpi = 160,
                ydpi = 160,
            ),
        )

        var vm = makeViewModel()
        vm.setState {
            it.copy(
                serverUrl = "https://immich.home.lan:2283",
                discovered = demoDiscovered,
                message = "2 Immich server(s) found.",
            )
        }
        paparazzi.snapshot(name = "tablet_01_server_discovered") { render(vm)() }

        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.API_KEY,
                serverUrl = "https://immich.home.lan:2283",
                apiKey = "a1b2c3d4e5f6g7h8i9j0",
            )
        }
        paparazzi.snapshot(name = "tablet_02_api_key") { render(vm)() }

        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.SCREENSAVER,
                serverUrl = "https://immich.home.lan:2283",
                connectedInfo = "Immich 2.3.1 · alex@example.com",
            )
        }
        paparazzi.snapshot(name = "tablet_03_screensaver") { render(vm)() }

        vm = makeViewModel()
        vm.setState {
            it.copy(
                step = SetupStep.API_KEY,
                serverUrl = "https://immich.home.lan:2283",
                apiKey = "a1b2c3d4e5f6g7h8i9j0",
            )
        }
        paparazzi.snapshot(name = "tablet_04_api_key_dark") { render(vm, dark = true)() }
    }

    @Test
    fun `medium landscape stays single column`() {
        // PIXEL landscape: 2400x1080 @420dpi ≈ 914x411dp → Medium width, not Expanded
        paparazzi.unsafeUpdateConfig(
            deviceConfig = DeviceConfig.PIXEL.copy(orientation = ScreenOrientation.LANDSCAPE),
        )
        val vm = makeViewModel()
        vm.setState { it.copy(serverUrl = "https://immich.home.lan:2283") }
        paparazzi.snapshot(name = "medium_01_server") { render(vm)() }
    }

}
