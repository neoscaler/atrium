package app.atrium.data.immich

import app.atrium.domain.ImmichRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ImmichDataModule {
    @Binds
    abstract fun immichRepository(impl: ImmichRepositoryImpl): ImmichRepository
}
