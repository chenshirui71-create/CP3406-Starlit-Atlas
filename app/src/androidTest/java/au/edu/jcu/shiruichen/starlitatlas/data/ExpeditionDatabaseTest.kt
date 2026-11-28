package au.edu.jcu.shiruichen.starlitatlas.data

import androidx.room.*
import androidx.test.platform.app.InstrumentationRegistry
import au.edu.jcu.shiruichen.starlitatlas.data.local.*
import au.edu.jcu.shiruichen.starlitatlas.data.remote.*
import au.edu.jcu.shiruichen.starlitatlas.data.repository.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import au.edu.jcu.shiruichen.starlitatlas.expedition.*
import java.time.*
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
            HistoryRevisionEntity::class,
        ],
    version = 3,
    exportSchema = false,
)
@TypeConverters(LearningConverters::class)
abstract class LegacyAtlasV3 : RoomDatabase() {
    abstract fun learningDao(): LearningDao
}

class ExpeditionDatabaseTest {
    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun db() = Room.inMemoryDatabaseBuilder(context, AtlasDatabase::class.java).build()

    private fun cache() =
        Room.inMemoryDatabaseBuilder(context, SkyCacheDatabase::class.java).build()

    private var calls = 0
    private val sky =
        object : SkyApi {
            override suspend fun forecast(
                latitude: Double,
                longitude: Double,
                timezone: String,
                hourly: String,
                daily: String,
                days: Int,
                timeformat: String,
            ): SkyForecastDto {
                calls++
                assertEquals(1.4, latitude, 0.00001)
                assertEquals(103.8, longitude, 0.00001)
                val date = LocalDate.now(ZoneOffset.UTC)
                val start = date.atTime(18, 0).toEpochSecond(ZoneOffset.UTC)
                return SkyForecastDto(
                    "UTC",
                    SkyHourlyDto(
                        (0..11).map { start + it * 3600 },
                        List(12) { 20 },
                        List(12) { 10 },
                    ),
                    SkyDailyDto(
                        listOf(
                            date.atStartOfDay().toEpochSecond(ZoneOffset.UTC),
                            date.plusDays(1).atStartOfDay().toEpochSecond(ZoneOffset.UTC),
                        ),
                        listOf(start - 43200, start + 43200),
                        listOf(start, start + 86400),
                    ),
                    SkyUnitsDto("%", "%"),
                )
            }
        }
    private val iss =
        object : IssApi {
            override suspend fun position(units: String): IssPositionDto = error("Not used")

            override suspend fun positions(
                timestamps: String,
                units: String,
            ): List<IssPositionDto> = error("Not used")
        }
    private val geo =
        object : GeoApi {
            override suspend fun search(
                name: String,
                count: Int,
                language: String,
                format: String,
            ) = GeoReply()
        }
    private val nasa =
        object : ApodApi {
            override suspend fun today(key: String, perPage: Int) =
                listOf(
                    Apod(
                        LocalDate.now(ZoneOffset.UTC).toString(),
                        "Test astronomy",
                        "Fixture explanation",
                        "https://example.org/test",
                        "video",
                    )
                )
        }

    private fun repo(db: AtlasDatabase, cache: SkyCacheDatabase) =
        DefaultExpeditionRepository(db, cache, sky, iss, geo, nasa)

    @Test
    fun v3UpgradePreservesHistoryAndAddsNewStorage() = runBlocking {
        val name = "phase9-${UUID.randomUUID()}.db"
        val old = Room.databaseBuilder(context, LegacyAtlasV3::class.java, name).build()
        old.learningDao()
            .insertAttempt(
                AttemptEntity("before", LearningTopic.PLANETS, Difficulty.EASY, 1000, 4, 3, 12)
            )
        old.close()
        val upgraded =
            Room.databaseBuilder(context, AtlasDatabase::class.java, name)
                .addMigrations(*AtlasDatabase.MIGRATIONS)
                .build()
        try {
            assertEquals(1, upgraded.learningDao().readAttempts().size)
            upgraded.expeditionDao().favorite(FavoriteEntity("2026-11-27", "{}"))
            assertEquals(1, upgraded.expeditionDao().favorites().first().size)
        } finally {
            upgraded.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun visualRoundIsIdempotentAndClearingRejectsStaleDrafts() = runBlocking {
        val db = db()
        val cache = cache()
        try {
            val repo = repo(db, cache)
            val rows = patterns.map { RecognitionAnswer(it.id, it.id) }
            repo.saveRecognition("one", rows, 12, 0)
            repo.saveRecognition("one", rows, 12, 0)
            repo.recordActive(12)
            repo.recordActive(8)
            val journal = repo.rebuildJournal()
            assertEquals(20L, journal.activeSeconds)
            assertEquals(1, journal.recognition.size)
            assertEquals(4, journal.days.single().questions)
            assertTrue(journal.badges.any { it.id == "pattern_explorer" })
            val privacy =
                RoomPrivacyRepository(
                    db,
                    cache,
                    object : SkyRepository {
                        override suspend fun load(city: SkyCity): SkyLoad = error("unused")

                        override suspend fun clearCache() {}
                    },
                )
            privacy.deleteLearningHistory()
            assertTrue(repo.rebuildJournal().recognition.isEmpty())
            assertEquals(0L, repo.rebuildJournal().activeSeconds)
            assertTrue(db.expeditionDao().badges().first().isEmpty())
            try {
                repo.saveRecognition("stale", rows, 12, 0)
                fail("Old draft must not recreate records")
            } catch (_: HistoryClearedException) {}
        } finally {
            db.close()
            cache.close()
        }
    }

    @Test
    fun favouritesPersistMetadataAndCanBeRemoved() = runBlocking {
        val db = db()
        val cache = cache()
        try {
            val repo = repo(db, cache)
            val item = repo.loadApod()
            repo.favorite(item, true)
            repo.favorite(item, true)
            assertEquals(listOf(item), repo.favorites.first())
            repo.favorite(item, false)
            assertTrue(repo.favorites.first().isEmpty())
        } finally {
            db.close()
            cache.close()
        }
    }

    @Test
    fun areaWeatherSendsRoundedCoordinatesAndReusesCache() = runBlocking {
        calls = 0
        val db = db()
        val cache = cache()
        try {
            val repo = repo(db, cache)
            val area = Area("City", 1.3521, 103.8198, "UTC")
            val first = repo.loadArea(area)
            assertFalse(first.second)
            assertEquals(82, first.first.score)
            val second = repo.loadArea(area)
            assertTrue(second.second)
            assertEquals(1, calls)
            repo.clearAreaCache()
            assertTrue(repo.forecasts.first().isEmpty())
        } finally {
            db.close()
            cache.close()
        }
    }
}
