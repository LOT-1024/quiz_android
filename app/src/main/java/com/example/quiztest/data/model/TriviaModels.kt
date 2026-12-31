package com.example.quiztest.data.model

import com.google.gson.annotations.SerializedName

data class TriviaCategory(
    val id: Int,
    val name: String
)

data class CategoryListResponse(
    @SerializedName("trivia_categories")
    val triviaCategories: List<TriviaCategory> = emptyList()
)

data class TriviaQuestionDto(
    val type: String? = null,
    val difficulty: String? = null,
    val category: String? = null,
    val question: String,
    @SerializedName("correct_answer")
    val correctAnswer: String,
    @SerializedName("incorrect_answers")
    val incorrectAnswers: List<String> = emptyList()
)

data class OpenTdbResponse(
    @SerializedName("response_code")
    val responseCode: Int,
    val results: List<TriviaQuestionDto> = emptyList()
)

enum class Difficulty(val apiValue: String?, val label: String) {
    ANY(null, "Any"),
    EASY("easy", "Easy"),
    MEDIUM("medium", "Medium"),
    HARD("hard", "Hard");

    companion object {
        fun fromString(value: String?): Difficulty {
            return entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: ANY
        }
    }
}

data class QuizQuestion(
    val id: String,
    val category: String,
    val difficulty: Difficulty,
    val questionText: String,
    val correctAnswer: String,
    val incorrectAnswers: List<String>,
    val options: List<String>
)

data class UserQuestionAnswer(
    val question: QuizQuestion,
    val selectedAnswer: String?,
    val isCorrect: Boolean,
    val isTimedOut: Boolean = false
)
