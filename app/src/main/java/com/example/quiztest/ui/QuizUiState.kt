package com.example.quiztest.ui

import com.example.quiztest.data.model.Difficulty
import com.example.quiztest.data.model.QuizQuestion
import com.example.quiztest.data.model.TriviaCategory
import com.example.quiztest.data.model.UserQuestionAnswer

enum class ScreenState {
    SETUP,
    LOADING,
    ACTIVE_QUIZ,
    RESULTS
}

data class QuizUiState(
    val currentScreen: ScreenState = ScreenState.SETUP,
    val isDarkTheme: Boolean = false,

    // Setup configuration
    val categories: List<TriviaCategory> = emptyList(),
    val selectedCategory: TriviaCategory? = null, // null means "All Categories"
    val selectedDifficulty: Difficulty = Difficulty.EASY,
    val questionCount: Int = 5,
    val timeLimitSeconds: Int = 15,
    val isLoadingCategories: Boolean = false,
    val isStartingQuiz: Boolean = false,
    val errorMessage: String? = null,

    // Active Quiz
    val questions: List<QuizQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val currentScore: Int = 0,
    val timeRemainingSeconds: Int = 15,
    val selectedOptionIndex: Int? = null,
    val isAnswerLocked: Boolean = false,
    val answersList: List<UserQuestionAnswer> = emptyList()
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentQuestionIndex)

    val progressFraction: Float
        get() = if (questions.isNotEmpty()) {
            (currentQuestionIndex.toFloat()) / questions.size.toFloat()
        } else 0f

    val correctCount: Int
        get() = answersList.count { it.isCorrect }

    val missedCount: Int
        get() = answersList.count { !it.isCorrect }

    val totalCount: Int
        get() = answersList.size

    val scorePercentage: Int
        get() = if (totalCount > 0) ((correctCount.toFloat() / totalCount.toFloat()) * 100).toInt() else 0

    val performanceMessage: String
        get() = when {
            scorePercentage == 100 -> "Flawless victory! Pure trivia mastery."
            scorePercentage >= 80 -> "Outstanding performance! Trivia wizard."
            scorePercentage >= 60 -> "Solid round. A few slipped through."
            scorePercentage >= 40 -> "Decent effort. Room for improvement."
            else -> "Tough board! Dust off and try again."
        }
}
