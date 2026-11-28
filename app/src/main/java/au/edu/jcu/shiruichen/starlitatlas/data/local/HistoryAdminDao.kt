package au.edu.jcu.shiruichen.starlitatlas.data.local

import androidx.room.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.HistoryCounts
import kotlinx.coroutines.flow.Flow

/**
 * Revision changes atomically with history deletion, so old drafts cannot save themselves again.
 */
@Entity(tableName = "history_revision")
data class HistoryRevisionEntity(@PrimaryKey val id: Int = 1, val generation: Long)

@Dao
interface HistoryAdminDao {
    @Query("SELECT generation FROM history_revision WHERE id = 1") suspend fun generation(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putRevision(row: HistoryRevisionEntity)

    @Query(
        "SELECT (SELECT COUNT(*) FROM quiz_attempt) AS quizRounds, (SELECT COUNT(*) FROM answer_record) AS answers, (SELECT COUNT(*) FROM iss_prediction) AS predictions"
    )
    fun counts(): Flow<HistoryCounts>

    @Query("DELETE FROM quiz_attempt") suspend fun deleteQuizHistory()

    @Query("DELETE FROM iss_prediction") suspend fun deletePredictions()
}
