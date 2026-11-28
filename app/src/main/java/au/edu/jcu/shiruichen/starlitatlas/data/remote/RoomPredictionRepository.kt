package au.edu.jcu.shiruichen.starlitatlas.data.remote

import androidx.room.withTransaction
import au.edu.jcu.shiruichen.starlitatlas.data.local.AtlasDatabase
import au.edu.jcu.shiruichen.starlitatlas.data.local.PredictionEntity
import au.edu.jcu.shiruichen.starlitatlas.data.local.asModel
import au.edu.jcu.shiruichen.starlitatlas.data.repository.PredictionRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.WallClock
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import java.util.UUID
import kotlinx.coroutines.flow.map

class RoomPredictionRepository(
    private val api: IssApi,
    private val database: AtlasDatabase,
    private val clock: WallClock,
) : PredictionRepository {
    private val dao = database.predictionDao()

    override suspend fun prepare(): PredictionRound {
        val revision = currentHistoryRevision()
        val sourceTime = clock.millis() / 1000
        val times = listOf(sourceTime - 600, sourceTime, sourceTime + 600)
        val samples = api.positions(times.joinToString(",")).map { it.asModel() }
        require(samples.size == 3 && samples.map { it.timestampSeconds }.toSet() == times.toSet()) {
            "Missing or mismatched ISS sample times."
        }
        val indexed = samples.associateBy { it.timestampSeconds }
        return PredictionRound(
            UUID.randomUUID().toString(),
            indexed.getValue(times[0]),
            indexed.getValue(times[1]),
            indexed.getValue(times[2]),
            revision,
        )
    }

    override suspend fun save(round: PredictionRound, guess: GeoGuess): PredictionAttempt {
        val error =
            PredictionScoring.errorKm(
                guess,
                GeoGuess(round.target.latitude, round.target.longitude),
            )
        val record =
            PredictionEntity(
                round.id,
                clock.millis(),
                round.current.timestampSeconds,
                round.target.timestampSeconds,
                round.current.latitude,
                round.current.longitude,
                guess.latitude,
                guess.longitude,
                round.target.latitude,
                round.target.longitude,
                error,
                PredictionScoring.points(error),
            )
        return database.withTransaction {
            if (currentHistoryRevision() != round.historyRevision) throw HistoryClearedException()
            dao.insert(record)
            requireNotNull(dao.find(round.id)).asModel()
        }
    }

    override suspend fun find(id: String) = dao.find(id)?.asModel()

    override suspend fun currentHistoryRevision(): Long =
        database.historyAdminDao().generation() ?: 0

    override val summary = dao.summary()
    override val recent = dao.recent().map { rows -> rows.map { it.asModel() } }
}
