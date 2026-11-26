package au.edu.jcu.shiruichen.starlitatlas.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [CelestialObjectEntity::class, QuestionEntity::class, AttemptEntity::class, AnswerEntity::class], version = 1, exportSchema = true)
@TypeConverters(LearningConverters::class)
abstract class AtlasDatabase : RoomDatabase() { abstract fun learningDao(): LearningDao }
