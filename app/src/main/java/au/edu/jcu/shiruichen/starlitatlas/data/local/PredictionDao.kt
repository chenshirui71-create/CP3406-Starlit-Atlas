package au.edu.jcu.shiruichen.starlitatlas.data.local

import androidx.room.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.PredictionAttempt
import au.edu.jcu.shiruichen.starlitatlas.domain.model.PredictionSummary
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "iss_prediction")
data class PredictionEntity(
    @PrimaryKey val sessionId: String,
    val completedAt: Long,
    val sourceTimeSeconds: Long,
    val targetTimeSeconds: Long,
    val startLatitude: Double,
    val startLongitude: Double,
    val guessLatitude: Double,
    val guessLongitude: Double,
    val targetLatitude: Double,
    val targetLongitude: Double,
    val errorKm: Double,
    val score: Int,
)

fun PredictionEntity.asModel() =
    PredictionAttempt(
        sessionId,
        completedAt,
        sourceTimeSeconds,
        targetTimeSeconds,
        startLatitude,
        startLongitude,
        guessLatitude,
        guessLongitude,
        targetLatitude,
        targetLongitude,
        errorKm,
        score,
    )

@Dao
interface PredictionDao {
    @Query("SELECT * FROM iss_prediction ORDER BY completedAt")
    fun allAttempts(): Flow<List<PredictionEntity>>

    @Query("SELECT * FROM iss_prediction ORDER BY completedAt")
    suspend fun readAttempts(): List<PredictionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insert(row: PredictionEntity): Long

    @Query("SELECT * FROM iss_prediction WHERE sessionId = :id")
    suspend fun find(id: String): PredictionEntity?

    @Query(
        "SELECT COUNT(*) AS attempts, AVG(errorKm) AS averageErrorKm, MAX(score) AS bestScore FROM iss_prediction"
    )
    fun summary(): Flow<PredictionSummary>

    @Query("SELECT * FROM iss_prediction ORDER BY completedAt DESC, sessionId LIMIT 10")
    fun recent(): Flow<List<PredictionEntity>>
}
