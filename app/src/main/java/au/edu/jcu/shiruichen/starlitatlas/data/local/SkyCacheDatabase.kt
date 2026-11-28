package au.edu.jcu.shiruichen.starlitatlas.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/** Disposable weather cache is separate from durable learning records. */
@Entity(tableName = "weather_cache")
data class SkyCacheEntity(
    @PrimaryKey val cityId: String,
    val fetchedAtMillis: Long,
    val payload: String,
)

@Dao
interface SkyCacheDao {
    @Query("SELECT * FROM weather_cache ORDER BY fetchedAtMillis DESC")
    fun observeAll(): Flow<List<SkyCacheEntity>>

    @Query("SELECT COUNT(*) FROM weather_cache") fun observeCount(): Flow<Int>

    @Query("SELECT * FROM weather_cache WHERE cityId = :cityId")
    suspend fun get(cityId: String): SkyCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(row: SkyCacheEntity)

    @Query("DELETE FROM weather_cache WHERE fetchedAtMillis < :cutoff")
    suspend fun prune(cutoff: Long)

    @Query("DELETE FROM weather_cache") suspend fun clear()
}

@Database(entities = [SkyCacheEntity::class], version = 1, exportSchema = true)
abstract class SkyCacheDatabase : RoomDatabase() {
    abstract fun cacheDao(): SkyCacheDao
}
