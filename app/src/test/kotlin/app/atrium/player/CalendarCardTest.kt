package app.atrium.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.atrium.core.designsystem.AtriumTheme
import app.atrium.core.model.CalendarEvent
import app.atrium.feature.player.CalendarOverlay
import app.atrium.feature.player.LocalClock
import app.atrium.feature.player.OverlaySize
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class CalendarCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun freezeClock() {
        composeRule.mainClock.autoAdvance = false
    }

    private fun event(id: Long, title: String, startLocal: LocalDateTime): CalendarEvent {
        val start = startLocal.atZone(ZoneId.systemDefault()).toInstant()
        return CalendarEvent(
            id = id,
            title = title,
            start = start,
            end = start.plusSeconds(3_600),
            allDay = false,
        )
    }

    @Test
    fun `swiping up advances through the stack and down returns`() {
        val events = listOf(
            event(1, "First event", LocalDateTime.of(2024, 11, 21, 17, 15)),
            event(2, "Second event", LocalDateTime.of(2024, 11, 21, 19, 0)),
            event(3, "Third event", LocalDateTime.of(2024, 11, 22, 8, 0)),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalClock provides { LocalDateTime.of(2024, 11, 21, 9, 41) }) {
                AtriumTheme(darkTheme = true) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
                        CalendarOverlay(
                            events = events,
                            size = OverlaySize.Regular,
                            maxEvents = 3,
                            hideTitles = false,
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("First event").assertExists()
        composeRule.onNodeWithText("5:15", substring = true).assertExists()
        composeRule.onNodeWithText("Nov", substring = true).assertExists()
        composeRule.onNodeWithText("1 / 3").assertExists()

        composeRule.onNodeWithText("First event").performTouchInput {
            swipe(start = center, end = Offset(center.x, center.y - 300f), durationMillis = 200)
        }
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Second event").assertExists()
        composeRule.onNodeWithText("First event").assertDoesNotExist()
        composeRule.onNodeWithText("2 / 3").assertExists()

        composeRule.onNodeWithText("Second event").performTouchInput {
            swipe(start = center, end = Offset(center.x, center.y - 300f), durationMillis = 200)
        }
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Third event").assertExists()
        composeRule.onNodeWithText("3 / 3").assertExists()

        composeRule.onNodeWithText("Third event").performTouchInput {
            swipe(start = center, end = Offset(center.x, center.y - 300f), durationMillis = 200)
        }
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("First event").assertExists()
        composeRule.onNodeWithText("1 / 3").assertExists()

        composeRule.onNodeWithText("First event").performTouchInput {
            swipe(start = center, end = Offset(center.x, center.y + 300f), durationMillis = 200)
        }
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Third event").assertExists()
        composeRule.onNodeWithText("3 / 3").assertExists()
    }

    @Test
    fun `stack rotates once per hour when no timed event is within six hours`() {
        val events = listOf(
            event(1, "First event", LocalDateTime.of(2024, 11, 21, 17, 0)),
            event(2, "Second event", LocalDateTime.of(2024, 11, 21, 19, 0)),
            event(3, "Third event", LocalDateTime.of(2024, 11, 22, 8, 0)),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalClock provides { LocalDateTime.of(2024, 11, 21, 9, 41) }) {
                AtriumTheme(darkTheme = true) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
                        CalendarOverlay(
                            events = events,
                            size = OverlaySize.Regular,
                            maxEvents = 3,
                            hideTitles = false,
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("First event").assertExists()
        composeRule.onNodeWithText("1 / 3").assertExists()

        composeRule.mainClock.advanceTimeBy(60 * 60 * 1000L)
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Second event").assertExists()
        composeRule.onNodeWithText("2 / 3").assertExists()

        composeRule.mainClock.advanceTimeBy(60 * 60 * 1000L)
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Third event").assertExists()
        composeRule.onNodeWithText("3 / 3").assertExists()
    }

    @Test
    fun `events within six hours are the only ones that rotate`() {
        val allDayStart = LocalDate.of(2024, 11, 21).atStartOfDay(ZoneOffset.UTC).toInstant()
        val events = listOf(
            CalendarEvent(
                id = 1,
                title = "Holiday",
                start = allDayStart,
                end = allDayStart.plus(Duration.ofDays(1)),
                allDay = true,
            ),
            event(2, "Soon", LocalDateTime.of(2024, 11, 21, 10, 15)),
            event(3, "Later near", LocalDateTime.of(2024, 11, 21, 14, 0)),
            event(4, "Later", LocalDateTime.of(2024, 11, 21, 18, 0)),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalClock provides { LocalDateTime.of(2024, 11, 21, 9, 41) }) {
                AtriumTheme(darkTheme = true) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
                        CalendarOverlay(
                            events = events,
                            size = OverlaySize.Regular,
                            maxEvents = 5,
                            hideTitles = false,
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Soon").assertExists()
        composeRule.onNodeWithText("1 / 4").assertExists()

        composeRule.mainClock.advanceTimeBy(60 * 60 * 1000L)
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Later near").assertExists()
        composeRule.onNodeWithText("2 / 4").assertExists()

        composeRule.mainClock.advanceTimeBy(60 * 60 * 1000L)
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Soon").assertExists()
        composeRule.onNodeWithText("1 / 4").assertExists()

        composeRule.onNodeWithText("Soon").performTouchInput {
            swipe(start = center, end = Offset(center.x, center.y - 300f), durationMillis = 200)
        }
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Later near").assertExists()
        composeRule.onNodeWithText("Later near").performTouchInput {
            swipe(start = center, end = Offset(center.x, center.y - 300f), durationMillis = 200)
        }
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Holiday").assertExists()
        composeRule.onNodeWithText("3 / 4").assertExists()
    }

    @Test
    fun `swiping the stack right dismisses it`() {
        var dismissed = false
        composeRule.setContent {
            CompositionLocalProvider(LocalClock provides { LocalDateTime.of(2024, 11, 21, 9, 41) }) {
                AtriumTheme(darkTheme = true) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
                        CalendarOverlay(
                            events = listOf(
                                event(1, "First event", LocalDateTime.of(2024, 11, 21, 10, 0)),
                            ),
                            size = OverlaySize.Regular,
                            maxEvents = 3,
                            hideTitles = false,
                            onDismiss = { dismissed = true },
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("First event").assertExists()

        composeRule.onNodeWithText("First event").performTouchInput {
            swipe(start = center, end = Offset(center.x + 300f, center.y), durationMillis = 150)
        }
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.waitForIdle()
        assertTrue(dismissed)
    }

    @Test
    fun `multi-day all-day event shows the remaining last day, not the past start`() {
        // Tuesday to Thursday all-day event, viewed on Wednesday evening.
        val start = LocalDate.of(2024, 11, 19).atStartOfDay(ZoneOffset.UTC).toInstant()
        val trip = CalendarEvent(
            id = 1,
            title = "Trip",
            start = start,
            end = start.plus(Duration.ofDays(3)),
            allDay = true,
        )
        composeRule.setContent {
            CompositionLocalProvider(
                LocalClock provides { LocalDateTime.of(2024, 11, 20, 20, 0) },
            ) {
                AtriumTheme(darkTheme = true) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
                        CalendarOverlay(
                            events = listOf(trip),
                            size = OverlaySize.Regular,
                            maxEvents = 5,
                            hideTitles = false,
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Until Thu").assertExists()
        composeRule.onNodeWithText("All day").assertExists()
        composeRule.onNodeWithText("Tue", substring = true).assertDoesNotExist()
    }
}
