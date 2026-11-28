package au.edu.jcu.shiruichen.starlitatlas.di

import au.edu.jcu.shiruichen.starlitatlas.data.local.AtlasDatabase
import au.edu.jcu.shiruichen.starlitatlas.data.remote.IssApi
import au.edu.jcu.shiruichen.starlitatlas.data.remote.RoomPredictionRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.PredictionRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.WallClock
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PredictionModule {
    @Provides
    @Singleton
    fun repository(api: IssApi, database: AtlasDatabase): PredictionRepository =
        RoomPredictionRepository(api, database, WallClock { System.currentTimeMillis() })
}
