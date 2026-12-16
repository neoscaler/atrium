package app.atrium.di

import app.atrium.data.calendar.CalendarProviderRepository
import app.atrium.data.immich.ImmichRepositoryImpl
import app.atrium.data.location.LocationManagerRepository
import app.atrium.data.weather.OpenMeteoRepository
import app.atrium.demo.DemoAwareCalendarRepository
import app.atrium.demo.DemoAwareImmichRepository
import app.atrium.demo.DemoAwareLocationRepository
import app.atrium.demo.DemoAwareWeatherRepository
import app.atrium.demo.FakeCalendarRepository
import app.atrium.demo.FakeImmichRepository
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.CalendarRepository
import app.atrium.domain.ImmichRepository
import app.atrium.domain.LocationRepository
import app.atrium.domain.WeatherRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun immichRepository(
        impl: ImmichRepositoryImpl,
        fake: FakeImmichRepository,
        settings: AppSettingsRepository,
    ): ImmichRepository = DemoAwareImmichRepository(impl, fake, settings)

    @Provides
    @Singleton
    fun weatherRepository(
        impl: OpenMeteoRepository,
        settings: AppSettingsRepository,
    ): WeatherRepository = DemoAwareWeatherRepository(impl, settings)

    @Provides
    @Singleton
    fun locationRepository(
        impl: LocationManagerRepository,
        settings: AppSettingsRepository,
    ): LocationRepository = DemoAwareLocationRepository(impl, settings)

    @Provides
    @Singleton
    fun calendarRepository(
        impl: CalendarProviderRepository,
        fake: FakeCalendarRepository,
        settings: AppSettingsRepository,
    ): CalendarRepository = DemoAwareCalendarRepository(impl, fake, settings)
}
