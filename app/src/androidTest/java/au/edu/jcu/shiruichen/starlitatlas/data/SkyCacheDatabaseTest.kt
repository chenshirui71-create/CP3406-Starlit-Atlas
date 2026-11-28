package au.edu.jcu.shiruichen.starlitatlas.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import au.edu.jcu.shiruichen.starlitatlas.data.local.SkyCacheDatabase
import au.edu.jcu.shiruichen.starlitatlas.data.local.SkyCacheEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SkyCacheDatabaseTest {
    @Test
    fun cityKeysReplaceOnlyTheirOwnRowAndExpiredRowsAreRemoved() = runBlocking {
        val database =
            Room.inMemoryDatabaseBuilder(
                    InstrumentationRegistry.getInstrumentation().targetContext,
                    SkyCacheDatabase::class.java,
                )
                .build()
        try {
            val dao = database.cacheDao()
            dao.put(SkyCacheEntity("SINGAPORE", 100, "old"))
            dao.put(SkyCacheEntity("BRISBANE", 200, "other city"))
            dao.put(SkyCacheEntity("SINGAPORE", 300, "updated"))
            assertEquals("updated", dao.get("SINGAPORE")?.payload)
            assertEquals("other city", dao.get("BRISBANE")?.payload)
            dao.prune(250)
            assertNull(dao.get("BRISBANE"))
            assertNotNull(dao.get("SINGAPORE"))
            dao.clear()
            assertNull(dao.get("SINGAPORE"))
        } finally {
            database.close()
        }
    }
}
