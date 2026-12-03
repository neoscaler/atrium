package app.atrium.core.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerLayoutTest {

    @Test
    fun `portrait window shows the whole image, never a pair`() {
        // tablet portrait (800x1280 dp) with a portrait and a landscape asset
        assertEquals(PlayerLayout.Mode.FIT_BLUR, PlayerLayout.mode(800, 1280, 1080, 1920))
        assertEquals(PlayerLayout.Mode.FIT_BLUR, PlayerLayout.mode(800, 1280, 1920, 1080))
        // phone portrait
        assertEquals(PlayerLayout.Mode.FIT_BLUR, PlayerLayout.mode(411, 891, 1080, 1920))
    }

    @Test
    fun `landscape window fills edge to edge`() {
        assertEquals(PlayerLayout.Mode.FULL_BLEED, PlayerLayout.mode(1280, 800, 1920, 1080))
        assertEquals(PlayerLayout.Mode.FULL_BLEED, PlayerLayout.mode(1280, 800, 4000, 1200))
    }

    @Test
    fun `landscape window pairs portrait assets with a partner`() {
        assertEquals(PlayerLayout.Mode.PORTRAIT_DUO, PlayerLayout.mode(1280, 800, 1080, 1920, paired = true))
        assertEquals(PlayerLayout.Mode.PORTRAIT_DUO, PlayerLayout.mode(891, 411, 900, 4000, paired = true))
    }

    @Test
    fun `landscape window shows a portrait without partner whole on a blurred fill`() {
        assertEquals(PlayerLayout.Mode.FIT_BLUR, PlayerLayout.mode(1280, 800, 1080, 1920))
        assertEquals(PlayerLayout.Mode.FIT_BLUR, PlayerLayout.mode(1280, 800, 1080, 1920, paired = false))
    }

    @Test
    fun `square and unknown sizes never letterbox`() {
        assertEquals(PlayerLayout.Mode.PORTRAIT_DUO, PlayerLayout.mode(600, 600, 1080, 1920, paired = true))
        assertEquals(PlayerLayout.Mode.FULL_BLEED, PlayerLayout.mode(1280, 800, null, null))
        assertEquals(PlayerLayout.Mode.FULL_BLEED, PlayerLayout.mode(1280, 800, 0, 0))
        assertEquals(PlayerLayout.Mode.FULL_BLEED, PlayerLayout.mode(0, 0, 1080, 1920))
    }
}
