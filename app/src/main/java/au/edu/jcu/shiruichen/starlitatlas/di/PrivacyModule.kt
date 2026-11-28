package au.edu.jcu.shiruichen.starlitatlas.di

import au.edu.jcu.shiruichen.starlitatlas.data.local.*
import au.edu.jcu.shiruichen.starlitatlas.data.repository.PrivacyRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.SkyRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PrivacyModule {
    @Provides
    @Singleton
    fun repository(
        database: AtlasDatabase,
        cache: SkyCacheDatabase,
        sky: SkyRepository,
    ): PrivacyRepository = RoomPrivacyRepository(database, cache, sky)
}
