package app.atrium.device

import android.Manifest
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.atrium.core.common.AppDispatchers
import app.atrium.data.calendar.CalendarProviderRepository
import java.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalendarProviderSmokeTest {

    @Test
    fun providerQueriesWorkWithReadPermission() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .grantRuntimePermission(context.packageName, Manifest.permission.READ_CALENDAR)

        val repository = CalendarProviderRepository(context, AppDispatchers())
        assertNotNull(repository.calendars())

        val from = Instant.now()
        val events = repository.upcoming(from, from.plusSeconds(3600), emptySet())
        assertTrue(events.isSuccess)
        assertNotNull(events.getOrNull())
    }
}
