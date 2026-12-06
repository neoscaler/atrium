package app.atrium.dream

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.findViewTreeOnBackPressedDispatcherOwner
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.savedstate.findViewTreeSavedStateRegistryOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.atrium.feature.dream.DreamOwner
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The dream hosts the player without an activity. The player installs a
 * [BackHandler], so the dream composition fails before its first frame if
 * [DreamOwner] does not provide the back dispatcher owner.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class DreamComposeHostTest {

    @Test
    fun playerBackHandlerResolvesTheDreamOwner() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val owner = DreamOwner().apply { onCreate() }

        val composeView = ComposeView(activity)
        owner.attachTo(composeView)
        activity.setContentView(composeView)
        // setContentView installs the activity owners again; a dream has none.
        activity.window.decorView.setTag(
            androidx.activity.R.id.view_tree_on_back_pressed_dispatcher_owner,
            null,
        )
        activity.window.decorView.setTag(
            androidx.navigationevent.R.id.view_tree_navigation_event_dispatcher_owner,
            null,
        )
        owner.onStartResume()

        var composed = false
        var backPressed = false
        composeView.setContent {
            composed = true
            BackHandler { backPressed = true }
        }
        shadowOf(Looper.getMainLooper()).idle()

        assertSame(owner, composeView.findViewTreeLifecycleOwner())
        assertSame(owner, composeView.findViewTreeViewModelStoreOwner())
        assertSame(owner, composeView.findViewTreeSavedStateRegistryOwner())
        assertSame(owner, composeView.findViewTreeOnBackPressedDispatcherOwner())
        assertTrue(composed)

        owner.onBackPressedDispatcher.onBackPressed()
        assertTrue(backPressed)
    }
}
