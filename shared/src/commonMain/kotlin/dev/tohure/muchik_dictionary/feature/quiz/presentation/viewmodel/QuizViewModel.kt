package dev.tohure.muchik_dictionary.feature.quiz.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.tohure.muchik_dictionary.feature.quiz.domain.usecase.GenerateQuizQuestionUseCase
import dev.tohure.muchik_dictionary.feature.quiz.presentation.state.QuizUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuizViewModel(
    private val generateQuestion: GenerateQuizQuestionUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        loadNextQuestion()
    }

    fun loadNextQuestion() {
        if (loadJob?.isActive == true) return
        loadJob =
            viewModelScope.launch {
                val question = generateQuestion()
                // La pregunta anterior se mantiene en pantalla hasta que llega la nueva, y todo el
                // estado de respuesta se reinicia en una sola actualización: sin parpadeo de carga.
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        question = question,
                        selectedOption = null,
                        isAnswered = false,
                        isCorrect = null,
                    )
                }
            }
    }

    fun onOptionSelected(option: String) {
        val state = _uiState.value
        if (state.isAnswered || loadJob?.isActive == true) return
        val question = state.question ?: return
        val correct = option == question.correctAnswer
        _uiState.update {
            it.copy(
                selectedOption = option,
                isAnswered = true,
                isCorrect = correct,
                score = if (correct) it.score + 10 else it.score,
            )
        }
    }
}
