package au.edu.jcu.shiruichen.starlitatlas.data.repository

import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyCity
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyLoad

interface SkyRepository {
    suspend fun load(city: SkyCity): SkyLoad

    suspend fun clearCache()
}

fun interface WallClock {
    fun millis(): Long
}
