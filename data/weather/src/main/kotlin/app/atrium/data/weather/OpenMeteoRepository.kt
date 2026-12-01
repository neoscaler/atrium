package app.atrium.data.weather

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.WeatherNow
import app.atrium.domain.WeatherRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val CACHE_TTL_MS = 10 * 60 * 1000L

@Serializable
internal data class ForecastResponse(val current: Current)

@Serializable
internal data class Current(
    val temperature_2m: Double,
    val weather_code: Int,
    val is_day: Int,
)

/**
 * Open-Meteo (keyless). 10-Minuten-Cache pro Standort.
 */
@Singleton
class OpenMeteoRepository @Inject constructor(
    private val httpClient: HttpClient,
    private val dispatchers: AppDispatchers,
) : WeatherRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private var cacheKey: String? = null
    private var cacheTime = 0L
    private var cacheValue: WeatherNow? = null

    override suspend fun currentWeather(latitude: Double, longitude: Double): Result<WeatherNow> =
        withContext(dispatchers.io) {
            val key = "${latitude.roundTo(2)}|${longitude.roundTo(2)}"
            mutex.withLock {
                val cached = cacheValue
                if (cached != null && cacheKey == key &&
                    System.currentTimeMillis() - cacheTime < CACHE_TTL_MS
                ) {
                    return@withLock Result.success(cached)
                }
                runCatching {
                    val response = httpClient.get("https://api.open-meteo.com/v1/forecast") {
                        parameter("latitude", latitude)
                        parameter("longitude", longitude)
                        parameter("current", "temperature_2m,weather_code,is_day")
                    }
                    val body = json.decodeFromString<ForecastResponse>(response.bodyAsText())
                    val now = WeatherNow(
                        temperatureC = body.current.temperature_2m,
                        weatherCode = body.current.weather_code,
                        isDay = body.current.is_day == 1,
                    )
                    cacheKey = key
                    cacheTime = System.currentTimeMillis()
                    cacheValue = now
                    now
                }
            }
        }

    private fun Double.roundTo(decimals: Int): Double {
        val factor = when (decimals) { 2 -> 100.0; 1 -> 10.0; else -> 1.0 }
        return kotlin.math.round(this * factor) / factor
    }
}
