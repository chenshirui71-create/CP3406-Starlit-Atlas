package au.edu.jcu.shiruichen.starlitatlas.di

import au.edu.jcu.shiruichen.starlitatlas.expedition.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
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
object ExpeditionModule {
    @Provides
    @Singleton
    fun expedition(repository: DefaultExpeditionRepository): ExpeditionRepository = repository

    private fun retrofit(base: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(base)
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .callTimeout(20, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(
                Json {
                        ignoreUnknownKeys = true
                        coerceInputValues = true
                    }
                    .asConverterFactory("application/json".toMediaType())
            )
            .build()

    @Provides
    @Singleton
    fun geo(): GeoApi = retrofit("https://geocoding-api.open-meteo.com/").create(GeoApi::class.java)

    @Provides
    @Singleton
    fun apod(): ApodApi = retrofit("https://science.nasa.gov/").create(ApodApi::class.java)
}
