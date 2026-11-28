package au.edu.jcu.shiruichen.starlitatlas.expedition

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "recognition_attempt")
data class RecognitionEntity(
    @PrimaryKey val id: String,
    val completedAt: Long,
    val answers: String,
    val seconds: Long,
)

@Entity(tableName = "badge")
data class BadgeEntity(@PrimaryKey val id: String, val unlockedAt: Long)

@Entity(tableName = "daily_stat")
data class DailyEntity(@PrimaryKey val date: String, val questions: Int, val seconds: Long)

@Entity(tableName = "apod_favorite")
data class FavoriteEntity(@PrimaryKey val date: String, val payload: String)

@Entity(tableName = "observation_cache")
data class ObservationEntity(
    @PrimaryKey val areaKey: String,
    val fetched: Long,
    val payload: String,
)

@Entity(tableName = "study_time")
data class StudyTimeEntity(@PrimaryKey val date: String, val seconds: Long)

/**
 * Queries keep learning records, derived milestones and disposable forecast cache separately
 * clearable.
 */
@Dao
interface ExpeditionDao {
    @Query("SELECT * FROM study_time ORDER BY date") fun studyTimes(): Flow<List<StudyTimeEntity>>

    @Query("SELECT * FROM study_time ORDER BY date")
    suspend fun readStudyTimes(): List<StudyTimeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun studyTime(row: StudyTimeEntity)

    @Query("DELETE FROM study_time") suspend fun clearStudyTime()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun recognition(row: RecognitionEntity): Long

    @Query("SELECT * FROM recognition_attempt ORDER BY completedAt DESC")
    fun recognitions(): Flow<List<RecognitionEntity>>

    @Query("SELECT * FROM recognition_attempt ORDER BY completedAt DESC")
    suspend fun allRecognition(): List<RecognitionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun badges(rows: List<BadgeEntity>)

    @Query("SELECT * FROM badge ORDER BY unlockedAt") suspend fun readBadges(): List<BadgeEntity>

    @Query("SELECT * FROM badge ORDER BY unlockedAt") fun badges(): Flow<List<BadgeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun daily(rows: List<DailyEntity>)

    @Query("SELECT * FROM daily_stat ORDER BY date") fun days(): Flow<List<DailyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun favorite(row: FavoriteEntity)

    @Query("DELETE FROM apod_favorite WHERE date=:date") suspend fun removeFavorite(date: String)

    @Query("SELECT * FROM apod_favorite ORDER BY date DESC")
    fun favorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun cache(row: ObservationEntity)

    @Query("SELECT * FROM observation_cache ORDER BY fetched DESC")
    fun forecasts(): Flow<List<ObservationEntity>>

    @Query("SELECT * FROM observation_cache WHERE areaKey=:key")
    suspend fun cache(key: String): ObservationEntity?

    @Query("DELETE FROM observation_cache WHERE fetched < :cutoff") suspend fun prune(cutoff: Long)

    @Query("DELETE FROM observation_cache") suspend fun clearCache()

    @Query("DELETE FROM recognition_attempt") suspend fun clearRecognition()

    @Query("DELETE FROM badge") suspend fun clearBadges()

    @Query("DELETE FROM daily_stat") suspend fun clearDays()

    @Query("DELETE FROM apod_favorite") suspend fun clearFavorites()
}
