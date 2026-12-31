package com.example.quiztest.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quiztest.data.model.Difficulty
import com.example.quiztest.data.model.TriviaCategory
import com.example.quiztest.data.model.UserQuestionAnswer
import com.example.quiztest.data.repository.QuizRepository
import com.example.quiztest.data.repository.SampleTriviaQuestions
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuizViewModel(
    private val repository: QuizRepository = QuizRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadCategories()
    }

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCategories = true) }
            val result = repository.fetchCategories()
            result.onSuccess { categories ->
                _uiState.update {
                    it.copy(
                        categories = categories,
                        isLoadingCategories = false
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(isLoadingCategories = false) }
            }
        }
    }

    fun refreshCategoriesIfNeeded() {
        if (_uiState.value.categories.isEmpty() ||
            _uiState.value.categories == SampleTriviaQuestions.defaultCategories
        ) {
            loadCategories()
        }
    }

    fun selectCategory(category: TriviaCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectDifficulty(difficulty: Difficulty) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
    }

    fun incrementQuestionCount() {
        _uiState.update {
            val newCount = (it.questionCount + 1).coerceAtMost(30)
            it.copy(questionCount = newCount)
        }
    }

    fun decrementQuestionCount() {
        _uiState.update {
            val newCount = (it.questionCount - 1).coerceAtLeast(1)
            it.copy(questionCount = newCount)
        }
    }

    fun setQuestionCount(count: Int) {
        _uiState.update {
            it.copy(questionCount = count.coerceIn(1, 30))
        }
    }

    fun selectTimeLimit(seconds: Int) {
        _uiState.update { it.copy(timeLimitSeconds = seconds) }
    }

    fun startQuiz() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isStartingQuiz = true,
                    errorMessage = null
                )
            }

            val result = repository.fetchQuestions(
                amount = state.questionCount,
                categoryId = state.selectedCategory?.id,
                difficulty = state.selectedDifficulty
            )

            result.onSuccess { questions ->
                if (questions.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            isStartingQuiz = false,
                            questions = questions,
                            currentQuestionIndex = 0,
                            currentScore = 0,
                            answersList = emptyList(),
                            currentScreen = ScreenState.ACTIVE_QUIZ
                        )
                    }
                    startQuestionTimer()
                } else {
                    _uiState.update {
                        it.copy(
                            isStartingQuiz = false,
                            errorMessage = "No questions found for the selected settings. Try changing difficulty or category."
                        )
                    }
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isStartingQuiz = false,
                        errorMessage = e.localizedMessage ?: "Failed to load questions. Please check internet connection."
                    )
                }
            }
        }
    }

    private fun startQuestionTimer() {
        timerJob?.cancel()
        val limit = _uiState.value.timeLimitSeconds
        _uiState.update {
            it.copy(
                timeRemainingSeconds = limit,
                selectedOptionIndex = null,
                isAnswerLocked = false
            )
        }

        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val currentRemaining = _uiState.value.timeRemainingSeconds
                if (currentRemaining > 1) {
                    _uiState.update { it.copy(timeRemainingSeconds = it.timeRemainingSeconds - 1) }
                } else {
                    _uiState.update { it.copy(timeRemainingSeconds = 0) }
                    handleTimeExpired()
                    break
                }
            }
        }
    }

    private fun handleTimeExpired() {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        if (state.isAnswerLocked) return

        _uiState.update { it.copy(isAnswerLocked = true) }

        val answerRecord = UserQuestionAnswer(
            question = question,
            selectedAnswer = null,
            isCorrect = false,
            isTimedOut = true
        )

        viewModelScope.launch {
            _uiState.update { it.copy(answersList = it.answersList + answerRecord) }
            delay(800)
            advanceToNextQuestionOrFinish()
        }
    }

    fun selectOption(index: Int, optionText: String) {
        val state = _uiState.value
        if (state.isAnswerLocked) return

        timerJob?.cancel()
        _uiState.update {
            it.copy(
                selectedOptionIndex = index,
                isAnswerLocked = true
            )
        }

        val question = state.currentQuestion ?: return
        val isCorrect = optionText == question.correctAnswer
        val answerRecord = UserQuestionAnswer(
            question = question,
            selectedAnswer = optionText,
            isCorrect = isCorrect,
            isTimedOut = false
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    currentScore = if (isCorrect) it.currentScore + 1 else it.currentScore,
                    answersList = it.answersList + answerRecord
                )
            }
            delay(750)
            advanceToNextQuestionOrFinish()
        }
    }

    private fun advanceToNextQuestionOrFinish() {
        val state = _uiState.value
        if (state.currentQuestionIndex + 1 < state.questions.size) {
            _uiState.update {
                it.copy(currentQuestionIndex = it.currentQuestionIndex + 1)
            }
            startQuestionTimer()
        } else {
            timerJob?.cancel()
            _uiState.update {
                it.copy(currentScreen = ScreenState.RESULTS)
            }
        }
    }

    fun playAgain() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                currentScreen = ScreenState.SETUP,
                errorMessage = null,
                selectedOptionIndex = null,
                isAnswerLocked = false
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
