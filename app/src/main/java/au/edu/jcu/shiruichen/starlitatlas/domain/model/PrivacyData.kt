package au.edu.jcu.shiruichen.starlitatlas.domain.model

data class HistoryCounts(val quizRounds: Int = 0, val answers: Int = 0, val predictions: Int = 0)

data class StoredDataCounts(
    val history: HistoryCounts = HistoryCounts(),
    val weatherEntries: Int = 0,
)

class HistoryClearedException :
    IllegalStateException("Learning history was deleted. Start a new round.")
