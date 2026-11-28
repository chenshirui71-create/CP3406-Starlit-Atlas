package au.edu.jcu.shiruichen.starlitatlas.data.repository

import au.edu.jcu.shiruichen.starlitatlas.domain.model.StoredDataCounts
import kotlinx.coroutines.flow.Flow

interface PrivacyRepository {
    val counts: Flow<StoredDataCounts>

    suspend fun deleteLearningHistory()

    suspend fun clearWeatherCache()
}
