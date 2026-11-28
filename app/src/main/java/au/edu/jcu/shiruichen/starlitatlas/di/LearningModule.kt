package au.edu.jcu.shiruichen.starlitatlas.di

import android.content.Context
import androidx.room.Room
import au.edu.jcu.shiruichen.starlitatlas.data.local.*
import au.edu.jcu.shiruichen.starlitatlas.data.repository.LearningRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LearningModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AtlasDatabase =
        Room.databaseBuilder(context, AtlasDatabase::class.java, "starlit_learning.db")
            .addMigrations(*AtlasDatabase.MIGRATIONS)
            .build()

    @Provides @Singleton fun repository(impl: RoomLearningRepository): LearningRepository = impl
}
