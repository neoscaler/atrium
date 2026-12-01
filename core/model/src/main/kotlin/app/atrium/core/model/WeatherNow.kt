package app.atrium.core.model

data class WeatherNow(
    val temperatureC: Double,
    val weatherCode: Int,
    val isDay: Boolean,
)

enum class WeatherKind {
    CLEAR,
    MAINLY_CLEAR,
    PARTLY_CLOUDY,
    OVERCAST,
    FOG,
    DRIZZLE,
    RAIN,
    SNOW,
    SHOWERS,
    THUNDERSTORM,
}

/** WMO-Wettercode → Kind (Open-Meteo). */
fun wmoToKind(code: Int): WeatherKind = when (code) {
    0 -> WeatherKind.CLEAR
    1 -> WeatherKind.MAINLY_CLEAR
    2 -> WeatherKind.PARTLY_CLOUDY
    3 -> WeatherKind.OVERCAST
    45, 48 -> WeatherKind.FOG
    51, 53, 55, 56, 57 -> WeatherKind.DRIZZLE
    61, 63, 65, 66, 67 -> WeatherKind.RAIN
    71, 73, 75, 77 -> WeatherKind.SNOW
    80, 81, 82 -> WeatherKind.SHOWERS
    85, 86 -> WeatherKind.SNOW
    95, 96, 99 -> WeatherKind.THUNDERSTORM
    else -> WeatherKind.OVERCAST
}
