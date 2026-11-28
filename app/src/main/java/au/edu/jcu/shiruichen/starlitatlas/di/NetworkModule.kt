package au.edu.jcu.shiruichen.starlitatlas.di

import android.os.SystemClock
import au.edu.jcu.shiruichen.starlitatlas.data.remote.IssApi
import au.edu.jcu.shiruichen.starlitatlas.data.remote.NetworkIssRepository
import au.edu.jcu.shiruichen.starlitatlas.data.remote.RateLimitedIssApi
import au.edu.jcu.shiruichen.starlitatlas.data.repository.IssRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.MonotonicClock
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
object NetworkModule {
    @Provides
    @Singleton
    fun provideIssApi(): IssApi {
        // No body logging, advertising identifiers, user coordinates or device IDs.
        val client =
            OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .callTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(false)
                .build()
        val raw =
            Retrofit.Builder()
                .baseUrl("https://api.wheretheiss.at/v1/")
                .client(client)
                .addConverterFactory(
                    Json { ignoreUnknownKeys = true }
                        .asConverterFactory("application/json".toMediaType())
                )
                .build()
                .create(IssApi::class.java)
        return RateLimitedIssApi(raw, MonotonicClock { SystemClock.elapsedRealtime() })
    }

    @Provides
    @Singleton
    fun provideIssRepository(api: IssApi): IssRepository =
        NetworkIssRepository(api, MonotonicClock { SystemClock.elapsedRealtime() })
}
