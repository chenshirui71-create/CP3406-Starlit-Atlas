package au.edu.jcu.shiruichen.starlitatlas.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import au.edu.jcu.shiruichen.starlitatlas.expedition.*

@Database(
    entities =
        [
            CelestialObjectEntity::class,
            QuestionEntity::class,
            AttemptEntity::class,
            AnswerEntity::class,
            PredictionEntity::class,
            HistoryRevisionEntity::class,
            RecognitionEntity::class,
            BadgeEntity::class,
            DailyEntity::class,
            FavoriteEntity::class,
            ObservationEntity::class,
            StudyTimeEntity::class,
        ],
    version = 4,
    exportSchema = true,
)
@TypeConverters(LearningConverters::class)
abstract class AtlasDatabase : RoomDatabase() {
    abstract fun expeditionDao(): ExpeditionDao

    abstract fun learningDao(): LearningDao

    abstract fun predictionDao(): PredictionDao

    abstract fun historyAdminDao(): HistoryAdminDao

    companion object {
        val MIGRATION_1_2 =
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `iss_prediction` (`sessionId` TEXT NOT NULL, `completedAt` INTEGER NOT NULL, `sourceTimeSeconds` INTEGER NOT NULL, `targetTimeSeconds` INTEGER NOT NULL, `startLatitude` REAL NOT NULL, `startLongitude` REAL NOT NULL, `guessLatitude` REAL NOT NULL, `guessLongitude` REAL NOT NULL, `targetLatitude` REAL NOT NULL, `targetLongitude` REAL NOT NULL, `errorKm` REAL NOT NULL, `score` INTEGER NOT NULL, PRIMARY KEY(`sessionId`))"
                    )
                }
            }
        val MIGRATION_2_3 =
            object : Migration(2, 3) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `history_revision` (`id` INTEGER NOT NULL, `generation` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                    )
                    db.execSQL(
                        "INSERT OR IGNORE INTO `history_revision` (`id`, `generation`) VALUES (1, 0)"
                    )
                }
            }
        val MIGRATION_3_4 =
            object : Migration(3, 4) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS recognition_attempt (id TEXT NOT NULL PRIMARY KEY, completedAt INTEGER NOT NULL, answers TEXT NOT NULL, seconds INTEGER NOT NULL)"
                    )
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS badge (id TEXT NOT NULL PRIMARY KEY, unlockedAt INTEGER NOT NULL)"
                    )
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS daily_stat (date TEXT NOT NULL PRIMARY KEY, questions INTEGER NOT NULL, seconds INTEGER NOT NULL)"
                    )
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS apod_favorite (date TEXT NOT NULL PRIMARY KEY, payload TEXT NOT NULL)"
                    )
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS study_time (date TEXT NOT NULL PRIMARY KEY, seconds INTEGER NOT NULL)"
                    )
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS observation_cache (areaKey TEXT NOT NULL PRIMARY KEY, fetched INTEGER NOT NULL, payload TEXT NOT NULL)"
                    )
                }
            }
        val MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
    }
}
