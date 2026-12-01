package app.atrium.data.weather

import app.atrium.domain.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class WeatherDataModule {
    @Binds
    abstract fun weatherRepository(impl: OpenMeteoRepository): WeatherRepository
}
