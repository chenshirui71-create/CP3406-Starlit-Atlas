package au.edu.jcu.shiruichen.starlitatlas.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.test.platform.app.InstrumentationRegistry
import au.edu.jcu.shiruichen.starlitatlas.data.local.*
import au.edu.jcu.shiruichen.starlitatlas.data.remote.*
import au.edu.jcu.shiruichen.starlitatlas.data.repository.WallClock
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/** Compiles the actual previous four-table definition to create a genuine v1 database. */
@Database(
    entities =
        [
            CelestialObjectEntity::class,
            QuestionEntity::class,
            AttemptEntity::class,
            AnswerEntity::class,
        ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(LearningConverters::class)
abstract class LegacyAtlasV1 : RoomDatabase() {
    abstract fun learningDao(): LearningDao
}

class PredictionDatabaseTest {
    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun migrationPreservesOldQuizResultsAndAddsPredictionStorage() = runBlocking {
        val name = "migration-${UUID.randomUUID()}.db"
        val old = Room.databaseBuilder(context, LegacyAtlasV1::class.java, name).build()
        try {
            old.learningDao()
                .insertAttempt(
                    AttemptEntity(
                        "old-round",
                        LearningTopic.PLANETS,
                        Difficulty.EASY,
                        1000,
                        4,
                        3,
                        60,
                    )
                )
            old.learningDao()
                .insertAnswers(
                    listOf(AnswerEntity("old-round", "q", 0, "Question", "A", "A", "Why", true))
                )
        } finally {
            old.close()
        }
        val upgraded =
            Room.databaseBuilder(context, AtlasDatabase::class.java, name)
                .addMigrations(*AtlasDatabase.MIGRATIONS)
                .build()
        try {
            assertEquals(1, upgraded.learningDao().observeSummary().first().attempts)
            assertEquals(3, upgraded.learningDao().observeSummary().first().correct)
            assertEquals(
                1,
                upgraded.learningDao().observeResult("old-round").first()!!.answers.size,
            )
            upgraded.predictionDao().insert(row())
            assertEquals(100, upgraded.predictionDao().find("new-round")?.score)
        } finally {
            upgraded.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun duplicateSubmissionIsCountedOnceAndResultsAreSeparatedFromQuizzes() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, AtlasDatabase::class.java).build()
        try {
            val repository = RoomPredictionRepository(fakeApi(), database, WallClock { 1_600_000L })
            val round = repository.prepare()
            val first = repository.save(round, GeoGuess(20.0, 40.0))
            val repeated = repository.save(round, GeoGuess(0.0, 0.0))
            assertEquals(first, repeated)
            assertEquals(1, repository.summary.first().attempts)
            assertEquals(0, database.learningDao().observeSummary().first().attempts)
            assertEquals(100, repository.summary.first().bestScore)
        } finally {
            database.close()
        }
    }

    @Test
    fun responseOrderDoesNotChangeWhichSampleIsTheTarget() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, AtlasDatabase::class.java).build()
        try {
            val round =
                RoomPredictionRepository(fakeApi(), database, WallClock { 1_600_000L }).prepare()
            assertEquals(1000L, round.earlier.timestampSeconds)
            assertEquals(1600L, round.current.timestampSeconds)
            assertEquals(2200L, round.target.timestampSeconds)
        } finally {
            database.close()
        }
    }

    private fun row() =
        PredictionEntity(
            "new-round",
            2000,
            1600,
            2200,
            10.0,
            20.0,
            20.0,
            40.0,
            20.0,
            40.0,
            0.0,
            100,
        )

    private fun fakeApi() =
        object : IssApi {
            override suspend fun position(units: String) = error("Unused")

            override suspend fun positions(timestamps: String, units: String) =
                listOf(
                    IssPositionDto(25544, 20.0, 40.0, 408.0, 2200, units),
                    IssPositionDto(25544, 0.0, 0.0, 408.0, 1000, units),
                    IssPositionDto(25544, 10.0, 20.0, 408.0, 1600, units),
                )
        }
}
