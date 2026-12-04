package app.atrium.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class TemperatureTest {

    @Test
    fun auto_followsFahrenheitCountries() {
        listOf("US", "LR", "MM", "BS", "BZ", "KY", "PW", "FM", "MH", "GU", "VI", "MP", "AS")
            .forEach { country ->
                assertEquals(
                    country,
                    TemperatureUnit.FAHRENHEIT,
                    TemperatureUnit.AUTO.resolve(country),
                )
            }
    }

    @Test
    fun auto_defaultsToCelsius() {
        listOf("DE", "FR", "GB", "CA", "", "XX").forEach { country ->
            assertEquals(country, TemperatureUnit.CELSIUS, TemperatureUnit.AUTO.resolve(country))
        }
    }

    @Test
    fun auto_ignoresLetterCase() {
        assertEquals(TemperatureUnit.FAHRENHEIT, TemperatureUnit.AUTO.resolve("us"))
    }

    @Test
    fun explicitUnit_winsOverRegion() {
        assertEquals(TemperatureUnit.CELSIUS, TemperatureUnit.CELSIUS.resolve("US"))
        assertEquals(TemperatureUnit.FAHRENHEIT, TemperatureUnit.FAHRENHEIT.resolve("DE"))
    }

    @Test
    fun format_roundsToWholeDegrees() {
        assertEquals("19°", formatTemperature(18.5, TemperatureUnit.CELSIUS))
        assertEquals("65°", formatTemperature(18.5, TemperatureUnit.FAHRENHEIT))
        assertEquals("32°", formatTemperature(0.0, TemperatureUnit.FAHRENHEIT))
        assertEquals("23°", formatTemperature(-5.0, TemperatureUnit.FAHRENHEIT))
    }
}
