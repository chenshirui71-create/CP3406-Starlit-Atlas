package au.edu.jcu.shiruichen.starlitatlas.data

import androidx.room.*
import androidx.test.platform.app.InstrumentationRegistry
import au.edu.jcu.shiruichen.starlitatlas.data.local.*
import au.edu.jcu.shiruichen.starlitatlas.data.remote.*
import au.edu.jcu.shiruichen.starlitatlas.data.repository.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

@Database(
    entities =
        [
            CelestialObjectEntity::class,
            QuestionEntity::class,
            AttemptEntity::class,
            AnswerEntity::class,
            PredictionEntity::class,
        ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(LearningConverters::class)
abstract class LegacyAtlasV2 : RoomDatabase() {
    abstract fun learningDao(): LearningDao

    abstract fun predictionDao(): PredictionDao
}

class PrivacyDatabaseTest {
    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun migrationFromV2KeepsBothKindsOfHistory() = runBlocking {
        val name = "privacy-migration-${UUID.randomUUID()}.db"
        val old = Room.databaseBuilder(context, LegacyAtlasV2::class.java, name).build()
        try {
            old.learningDao()
                .insertAttempt(
                    AttemptEntity("old", LearningTopic.PLANETS, Difficulty.EASY, 1000, 1, 1, 10)
                )
            old.learningDao()
                .insertAnswers(listOf(AnswerEntity("old", "q", 0, "Q", "A", "A", "Why", true)))
            old.predictionDao().insert(predictionRow())
        } finally {
            old.close()
        }
        val upgraded =
            Room.databaseBuilder(context, AtlasDatabase::class.java, name)
                .addMigrations(*AtlasDatabase.MIGRATIONS)
                .build()
        try {
            val counts = upgraded.historyAdminDao().counts().first()
            assertEquals(HistoryCounts(1, 1, 1), counts)
            assertEquals(0L, upgraded.historyAdminDao().generation())
        } finally {
            upgraded.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun deletionClearsHistoryKeepsContentAndRejectsOldDrafts() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AtlasDatabase::class.java).build()
        val cache = Room.inMemoryDatabaseBuilder(context, SkyCacheDatabase::class.java).build()
        try {
            val learning = RoomLearningRepository(db, context)
            val questions = learning.questions(LearningTopic.PLANETS, Difficulty.EASY)
            val selections = questions.map { QuizSelection(it.id, 0) }
            learning.saveAttempt(
                "before",
                LearningTopic.PLANETS,
                Difficulty.EASY,
                selections,
                10,
                0,
            )
            val predictions = RoomPredictionRepository(fakeApi(), db, WallClock { 1_600_000L })
            val oldRound = predictions.prepare()
            predictions.save(oldRound, GeoGuess(20.0, 40.0))
            cache.cacheDao().put(SkyCacheEntity("singapore", 1000, "cached"))
            val privacy = repository(db, cache)
            assertEquals(HistoryCounts(1, 4, 1), privacy.counts.first().history)
            privacy.deleteLearningHistory()
            assertEquals(StoredDataCounts(HistoryCounts(), 1), privacy.counts.first())
            assertEquals(24, db.learningDao().questionCount())
            assertEquals(8, learning.observeObjects().first().size)
            assertEquals(1L, learning.currentHistoryRevision())
            try {
                learning.saveAttempt(
                    "stale",
                    LearningTopic.PLANETS,
                    Difficulty.EASY,
                    selections,
                    10,
                    0,
                )
                fail("Old quiz draft must not recreate history")
            } catch (_: HistoryClearedException) {}
            try {
                predictions.save(oldRound, GeoGuess(20.0, 40.0))
                fail("Old ISS draft must not recreate history")
            } catch (_: HistoryClearedException) {}
            learning.saveAttempt("after", LearningTopic.PLANETS, Difficulty.EASY, selections, 10, 1)
            predictions.save(predictions.prepare(), GeoGuess(20.0, 40.0))
            assertEquals(HistoryCounts(1, 4, 1), privacy.counts.first().history)
            privacy.clearWeatherCache()
            assertEquals(StoredDataCounts(HistoryCounts(1, 4, 1), 0), privacy.counts.first())
            assertEquals(1L, learning.currentHistoryRevision())
        } finally {
            db.close()
            cache.close()
        }
    }

    @Test
    fun failedDeletionRollsBackAnswersPredictionsAndRevisionTogether() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AtlasDatabase::class.java).build()
        val cache = Room.inMemoryDatabaseBuilder(context, SkyCacheDatabase::class.java).build()
        try {
            db.learningDao()
                .insertAttempt(
                    AttemptEntity("old", LearningTopic.PLANETS, Difficulty.EASY, 1000, 1, 1, 10)
                )
            db.learningDao()
                .insertAnswers(listOf(AnswerEntity("old", "q", 0, "Q", "A", "A", "Why", true)))
            db.predictionDao().insert(predictionRow())
            db.openHelper.writableDatabase.execSQL(
                "CREATE TRIGGER reject_history_delete BEFORE DELETE ON iss_prediction BEGIN SELECT RAISE(ABORT, 'test failure'); END"
            )
            val privacy = repository(db, cache)
            var failed = false
            try {
                privacy.deleteLearningHistory()
            } catch (_: Exception) {
                failed = true
            }
            assertTrue(failed)
            assertEquals(HistoryCounts(1, 1, 1), privacy.counts.first().history)
            assertEquals(0L, db.historyAdminDao().generation() ?: 0L)
        } finally {
            db.close()
            cache.close()
        }
    }

    private fun repository(db: AtlasDatabase, cache: SkyCacheDatabase) =
        RoomPrivacyRepository(
            db,
            cache,
            object : SkyRepository {
                override suspend fun load(city: SkyCity): SkyLoad = error("Not used")

                override suspend fun clearCache() = cache.cacheDao().clear()
            },
        )

    private fun predictionRow() =
        PredictionEntity("iss", 2000, 1600, 2200, 10.0, 20.0, 20.0, 40.0, 20.0, 40.0, 0.0, 100)

    private fun fakeApi() =
        object : IssApi {
            override suspend fun position(units: String): IssPositionDto = error("Not used")

            override suspend fun positions(timestamps: String, units: String) =
                listOf(
                    IssPositionDto(25544, 0.0, 0.0, 408.0, 1000, units),
                    IssPositionDto(25544, 10.0, 20.0, 408.0, 1600, units),
                    IssPositionDto(25544, 20.0, 40.0, 408.0, 2200, units),
                )
        }
}
