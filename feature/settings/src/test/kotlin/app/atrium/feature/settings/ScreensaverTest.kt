package app.atrium.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreensaverTest {

    private val pkg = "io.github.neoscaler.atrium"
    private val own = "$pkg/app.atrium.feature.dream.AtriumDream"

    @Test
    fun `eigener Dienst eingeschaltet ist aktiv`() {
        assertEquals(ScreensaverState.ACTIVE, screensaverState(true, own, pkg))
    }

    @Test
    fun `eigener Dienst bei ausgeschaltetem Schoner ist deaktiviert`() {
        assertEquals(ScreensaverState.DISABLED, screensaverState(false, own, pkg))
    }

    @Test
    fun `fremder Dienst ist nicht ausgewaehlt`() {
        val other = "com.android.dreams.phototable/com.android.dreams.phototable.PhotoTable"
        assertEquals(ScreensaverState.NOT_SELECTED, screensaverState(true, other, pkg))
    }

    @Test
    fun `leere oder fehlende Auswahl ist nicht ausgewaehlt`() {
        assertEquals(ScreensaverState.NOT_SELECTED, screensaverState(true, null, pkg))
        assertEquals(ScreensaverState.NOT_SELECTED, screensaverState(true, "", pkg))
        assertEquals(ScreensaverState.NOT_SELECTED, screensaverState(true, "kaputt", pkg))
    }

    @Test
    fun `mehrere Eintraege werden durchsucht`() {
        val both = "com.android.dreams.phototable/com.android.dreams.phototable.PhotoTable:$own"
        assertEquals(ScreensaverState.ACTIVE, screensaverState(true, both, pkg))
    }
}
