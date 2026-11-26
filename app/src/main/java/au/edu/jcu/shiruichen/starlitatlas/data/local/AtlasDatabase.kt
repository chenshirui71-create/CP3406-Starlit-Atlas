package au.edu.jcu.shiruichen.starlitatlas.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [CelestialObjectEntity::class, QuestionEntity::class, AttemptEntity::class, AnswerEntity::class, PredictionEntity::class], version = 2, exportSchema = true)
@TypeConverters(LearningConverters::class)
abstract class AtlasDatabase : RoomDatabase() {
    abstract fun learningDao(): LearningDao
    abstract fun predictionDao(): PredictionDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `iss_prediction` (`sessionId` TEXT NOT NULL, `completedAt` INTEGER NOT NULL, `sourceTimeSeconds` INTEGER NOT NULL, `targetTimeSeconds` INTEGER NOT NULL, `startLatitude` REAL NOT NULL, `startLongitude` REAL NOT NULL, `guessLatitude` REAL NOT NULL, `guessLongitude` REAL NOT NULL, `targetLatitude` REAL NOT NULL, `targetLongitude` REAL NOT NULL, `errorKm` REAL NOT NULL, `score` INTEGER NOT NULL, PRIMARY KEY(`sessionId`))")
            }
        }
    }
}
