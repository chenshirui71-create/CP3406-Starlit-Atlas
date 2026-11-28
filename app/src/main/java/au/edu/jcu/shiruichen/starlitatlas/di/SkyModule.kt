package au.edu.jcu.shiruichen.starlitatlas.di

import android.content.Context
import android.os.SystemClock
import androidx.room.Room
import au.edu.jcu.shiruichen.starlitatlas.data.local.SkyCacheDatabase
import au.edu.jcu.shiruichen.starlitatlas.data.remote.CachedSkyRepository
import au.edu.jcu.shiruichen.starlitatlas.data.remote.SkyApi
import au.edu.jcu.shiruichen.starlitatlas.data.repository.MonotonicClock
import au.edu.jcu.shiruichen.starlitatlas.data.repository.SkyRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.WallClock
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object SkyModule {
    @Provides
    @Singleton
    fun skyDatabase(@ApplicationContext context: Context): SkyCacheDatabase =
        Room.databaseBuilder(context, SkyCacheDatabase::class.java, "starlit_weather_cache.db")
            .build()

    @Provides
    @Singleton
    fun skyApi(): SkyApi =
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .callTimeout(15, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(false)
                    .build()
            )
            .addConverterFactory(
                Json { ignoreUnknownKeys = true }
                    .asConverterFactory("application/json".toMediaType())
            )
            .build()
            .create(SkyApi::class.java)

    @Provides
    @Singleton
    fun skyRepository(api: SkyApi, database: SkyCacheDatabase): SkyRepository =
        CachedSkyRepository(
            api,
            database.cacheDao(),
            WallClock { System.currentTimeMillis() },
            MonotonicClock { SystemClock.elapsedRealtime() },
        )
}
