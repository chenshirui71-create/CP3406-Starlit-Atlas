package au.edu.jcu.shiruichen.starlitatlas.di

import au.edu.jcu.shiruichen.starlitatlas.data.local.DataStoreSettingsRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Binds repository interfaces to their implementations so callers never see the concrete type. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: DataStoreSettingsRepository): SettingsRepository
}
