package au.edu.jcu.shiruichen.starlitatlas.ui.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import au.edu.jcu.shiruichen.starlitatlas.data.repository.LearningRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import au.edu.jcu.shiruichen.starlitatlas.ui.navigation.QuizRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class QuizUiState(
    val loading: Boolean = true,
    val questions: List<QuizQuestion> = emptyList(),
    val index: Int = 0,
    val answers: List<Int> = emptyList(),
    val saving: Boolean = false,
    val error: String? = null,
    val completedId: String? = null,
)

@HiltViewModel
class QuizViewModel
@Inject
constructor(private val repository: LearningRepository, private val saved: SavedStateHandle) :
    ViewModel() {
    private val route = saved.toRoute<QuizRoute>()
    private val topic = LearningTopic.entries.firstOrNull { it.name == route.topic }
    private val difficulty = Difficulty.entries.firstOrNull { it.name == route.difficulty }
    private val sessionId =
        saved.get<String>("sessionId")
            ?: UUID.randomUUID().toString().also { saved["sessionId"] = it }
    private val startedAt =
        saved.get<Long>("startedAt") ?: System.currentTimeMillis().also { saved["startedAt"] = it }
    private val mutableState = MutableStateFlow(QuizUiState())
    val state = mutableState.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (!mutableState.value.loading && mutableState.value.questions.isNotEmpty()) return
        mutableState.value = QuizUiState()
        viewModelScope.launch {
            try {
                require(topic != null && difficulty != null)
                val revision =
                    saved.get<Long>("historyRevision")
                        ?: (if (saved.contains("questionIds")) 0L
                            else repository.currentHistoryRevision())
                            .also { saved["historyRevision"] = it }
                if (revision != repository.currentHistoryRevision()) throw HistoryClearedException()
                val ids = saved.get<ArrayList<String>>("questionIds")
                val questions =
                    if (ids != null) repository.restoreQuestions(ids)
                    else repository.questions(topic, difficulty).shuffled().take(4)
                require(questions.size == 4)
                saved["questionIds"] = ArrayList(questions.map { it.id })
                val answers =
                    saved.get<IntArray>("answers")?.toList()?.takeIf { it.size == questions.size }
                        ?: List(questions.size) { -1 }
                val index = (saved.get<Int>("questionIndex") ?: 0).coerceIn(questions.indices)
                mutableState.value =
                    QuizUiState(
                        loading = false,
                        questions = questions,
                        answers = answers,
                        index = index,
                        completedId = saved["completedId"],
                    )
            } catch (error: CancellationException) {
                throw error
            } catch (_: HistoryClearedException) {
                mutableState.value =
                    QuizUiState(
                        loading = false,
                        error = "History was deleted. Go back to learning and start a new round.",
                    )
            } catch (_: Exception) {
                mutableState.value =
                    QuizUiState(
                        loading = false,
                        error = "This round could not be loaded. Try again.",
                    )
            }
        }
    }

    fun choose(option: Int) {
        val current = state.value
        if (
            current.loading ||
                current.saving ||
                current.completedId != null ||
                current.questions.isEmpty()
        )
            return
        if (
            current.answers[current.index] != -1 ||
                option !in current.questions[current.index].options.indices
        )
            return
        val answers = current.answers.toMutableList().also { it[current.index] = option }
        saved["answers"] = answers.toIntArray()
        mutableState.value = current.copy(answers = answers, error = null)
    }

    fun next() {
        val current = state.value
        if (
            current.questions.isEmpty() ||
                current.saving ||
                current.answers[current.index] == -1 ||
                current.completedId != null
        )
            return
        if (current.index < current.questions.lastIndex) {
            val nextIndex = current.index + 1
            saved["questionIndex"] = nextIndex
            mutableState.value = current.copy(index = nextIndex, error = null)
        } else {
            mutableState.value = current.copy(saving = true, error = null)
            viewModelScope.launch {
                try {
                    val selections =
                        current.questions.mapIndexed { index, q ->
                            QuizSelection(q.id, current.answers[index])
                        }
                    val elapsed = ((System.currentTimeMillis() - startedAt) / 1000).coerceAtLeast(0)
                    repository.saveAttempt(
                        sessionId,
                        requireNotNull(topic),
                        requireNotNull(difficulty),
                        selections,
                        elapsed,
                        requireNotNull(saved.get<Long>("historyRevision")),
                    )
                    saved["completedId"] = sessionId
                    mutableState.update { it.copy(saving = false, completedId = sessionId) }
                } catch (error: CancellationException) {
                    throw error
                } catch (_: HistoryClearedException) {
                    mutableState.value =
                        QuizUiState(
                            loading = false,
                            error =
                                "History was deleted. Go back to learning and start a new round.",
                        )
                } catch (_: Exception) {
                    mutableState.update {
                        it.copy(
                            saving = false,
                            error = "The result was not saved. Tap Finish to retry.",
                        )
                    }
                }
            }
        }
    }
}
