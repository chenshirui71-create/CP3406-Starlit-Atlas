package au.edu.jcu.shiruichen.starlitatlas.data.repository

import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import kotlinx.coroutines.flow.Flow

interface PredictionRepository {
    suspend fun prepare(): PredictionRound

    suspend fun currentHistoryRevision(): Long = 0

    suspend fun save(round: PredictionRound, guess: GeoGuess): PredictionAttempt

    suspend fun find(id: String): PredictionAttempt?

    val summary: Flow<PredictionSummary>
    val recent: Flow<List<PredictionAttempt>>
}
