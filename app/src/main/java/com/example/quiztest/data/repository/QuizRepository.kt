package com.example.quiztest.data.repository

import com.example.quiztest.data.api.OpenTdbApi
import com.example.quiztest.data.api.RetrofitClient
import com.example.quiztest.data.model.Difficulty
import com.example.quiztest.data.model.QuizQuestion
import com.example.quiztest.data.model.TriviaCategory
import com.example.quiztest.util.AppLogger
import com.example.quiztest.util.HtmlDecoder
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.UUID

class QuizRepository(
    private val api: OpenTdbApi = RetrofitClient.api,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun fetchCategories(): Result<List<TriviaCategory>> = withContext(ioDispatcher) {
        var lastException: Exception? = null
        for (attempt in 1..3) {
            try {
                AppLogger.d("QUIZ_API", "Calling getCategories() (attempt $attempt)...")
                val response = api.getCategories()
                AppLogger.d("QUIZ_API", "getCategories() success, categories count: ${response.triviaCategories.size}")
                if (response.triviaCategories.isNotEmpty()) {
                    return@withContext Result.success(response.triviaCategories)
                }
            } catch (e: Exception) {
                lastException = e
                AppLogger.w("QUIZ_API", "getCategories() attempt $attempt failed: ${e.message}")
                if (attempt < 3) {
                    delay(1000)
                }
            }
        }
        AppLogger.e("QUIZ_API", "All getCategories() attempts failed, falling back to defaultCategories", lastException)
        Result.success(SampleTriviaQuestions.defaultCategories)
    }

    suspend fun fetchQuestions(
        amount: Int,
        categoryId: Int?,
        difficulty: Difficulty
    ): Result<List<QuizQuestion>> = withContext(ioDispatcher) {
        var lastException: Exception? = null
        for (attempt in 1..2) {
            try {
                AppLogger.d("QUIZ_API", "Calling getQuestions(amount=$amount, categoryId=$categoryId, difficulty=${difficulty.apiValue}, attempt=$attempt)...")
                val response = api.getQuestions(
                    amount = amount,
                    categoryId = categoryId,
                    difficulty = difficulty.apiValue,
                    type = "multiple"
                )

                AppLogger.d("QUIZ_API", "getQuestions() responseCode=${response.responseCode}, results count=${response.results.size}")
                if (response.responseCode == 0 && response.results.isNotEmpty()) {
                    val questions = response.results.map { dto ->
                        val decodedQuestion = HtmlDecoder.decode(dto.question)
                        val decodedCorrect = HtmlDecoder.decode(dto.correctAnswer)
                        val decodedIncorrect = dto.incorrectAnswers.map { HtmlDecoder.decode(it) }
                        val allOptions = (decodedIncorrect + decodedCorrect).shuffled()
                        val catName = HtmlDecoder.decode(dto.category ?: "General")
                            .replace("Entertainment: ", "")
                            .replace("Science: ", "")

                        QuizQuestion(
                            id = UUID.randomUUID().toString(),
                            category = catName,
                            difficulty = Difficulty.fromString(dto.difficulty),
                            questionText = decodedQuestion,
                            correctAnswer = decodedCorrect,
                            incorrectAnswers = decodedIncorrect,
                            options = allOptions
                        )
                    }
                    return@withContext Result.success(questions)
                }
            } catch (e: Exception) {
                lastException = e
                AppLogger.w("QUIZ_API", "getQuestions() attempt $attempt failed: ${e.message}")
                if (attempt < 2) {
                    delay(1000)
                }
            }
        }
        AppLogger.w("QUIZ_API", "Using fallback questions for quiz", lastException)
        val fallbackList = getFallbackQuestions(amount, difficulty)
        Result.success(fallbackList)
    }

    private fun getFallbackQuestions(amount: Int, difficulty: Difficulty): List<QuizQuestion> {
        val pool = SampleTriviaQuestions.sampleQuestions
        val filtered = if (difficulty == Difficulty.ANY) {
            pool
        } else {
            val match = pool.filter { it.difficulty == difficulty }
            if (match.isNotEmpty()) match else pool
        }
        val shuffled = filtered.shuffled()
        return if (shuffled.size >= amount) {
            shuffled.take(amount)
        } else {
            generateSequence { shuffled }.flatten().take(amount).map {
                it.copy(id = UUID.randomUUID().toString(), options = it.options.shuffled())
            }.toList()
        }
    }
}
