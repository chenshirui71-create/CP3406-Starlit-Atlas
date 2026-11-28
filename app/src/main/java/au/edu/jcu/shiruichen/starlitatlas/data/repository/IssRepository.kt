package au.edu.jcu.shiruichen.starlitatlas.data.repository

import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssPosition

interface IssRepository {
    fun cachedPosition(): IssPosition?

    suspend fun fetchPosition(): IssPosition
}

fun interface MonotonicClock {
    fun millis(): Long
}

class IssCooldownException : Exception("Please wait a few seconds before retrying.")
