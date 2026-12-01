package app.atrium.domain

import app.atrium.core.model.WeatherNow

interface WeatherRepository {
    suspend fun currentWeather(latitude: Double, longitude: Double): Result<WeatherNow>
}
