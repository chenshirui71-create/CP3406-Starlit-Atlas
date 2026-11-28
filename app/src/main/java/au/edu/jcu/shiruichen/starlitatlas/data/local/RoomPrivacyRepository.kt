package au.edu.jcu.shiruichen.starlitatlas.data.local

import androidx.room.withTransaction
import au.edu.jcu.shiruichen.starlitatlas.data.repository.PrivacyRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.SkyRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.StoredDataCounts
import kotlinx.coroutines.flow.combine

class RoomPrivacyRepository(
    private val database: AtlasDatabase,
    cache: SkyCacheDatabase,
    private val skyRepository: SkyRepository,
) : PrivacyRepository {
    private val admin = database.historyAdminDao()
    override val counts =
        combine(admin.counts(), cache.cacheDao().observeCount()) { history, weather ->
            StoredDataCounts(history, weather)
        }

    override suspend fun deleteLearningHistory() =
        database.withTransaction {
            val next = Math.addExact(admin.generation() ?: 0, 1L)
            admin.deleteQuizHistory() // Answer rows cascade with the attempt foreign key.
            admin.deletePredictions()
            database.expeditionDao().clearRecognition()
            database.expeditionDao().clearDays()
            database.expeditionDao().clearStudyTime()
            database.expeditionDao().clearBadges()
            admin.putRevision(HistoryRevisionEntity(generation = next))
        }

    // Uses the weather repository's mutex; a request already in flight finishes before clearing.
    override suspend fun clearWeatherCache() = skyRepository.clearCache()
}
