package app.atrium.data.weather

import app.atrium.core.model.WeatherKind
import app.atrium.core.model.wmoToKind
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenMeteoParseTest {

    @Test
    fun parsesCurrentWeather() {
        val json = Json { ignoreUnknownKeys = true }
        val sample = """{"current":{"time":"2026-12-01T15:00","temperature_2m":4.2,"weather_code":61,"is_day":1}}"""
        val dto = json.decodeFromString(
            kotlinx.serialization.serializer<ForecastResponse>(), sample,
        )
        assertEquals(4.2, dto.current.temperature_2m, 0.001)
        assertEquals(61, dto.current.weather_code)
    }

    @Test
    fun wmoMapping() {
        assertEquals(WeatherKind.CLEAR, wmoToKind(0))
        assertEquals(WeatherKind.RAIN, wmoToKind(61))
        assertEquals(WeatherKind.THUNDERSTORM, wmoToKind(99))
        assertEquals(WeatherKind.SNOW, wmoToKind(75))
        assertEquals(WeatherKind.FOG, wmoToKind(45))
    }
}
