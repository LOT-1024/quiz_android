package com.example.quiztest

import com.example.quiztest.data.api.OpenTdbApi
import com.example.quiztest.data.model.CategoryListResponse
import com.example.quiztest.data.model.Difficulty
import com.example.quiztest.data.model.OpenTdbResponse
import com.example.quiztest.data.model.QuizQuestion
import com.example.quiztest.data.model.TriviaCategory
import com.example.quiztest.data.model.TriviaQuestionDto
import com.example.quiztest.data.model.UserQuestionAnswer
import com.example.quiztest.data.repository.QuizRepository
import com.example.quiztest.data.repository.SampleTriviaQuestions
import com.example.quiztest.ui.QuizUiState
import com.example.quiztest.ui.QuizViewModel
import com.example.quiztest.ui.ScreenState
import com.example.quiztest.util.HtmlDecoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeOpenTdbApi : OpenTdbApi {
    override suspend fun getCategories(): CategoryListResponse =
        CategoryListResponse(triviaCategories = SampleTriviaQuestions.defaultCategories)

    override suspend fun getQuestions(
        amount: Int,
        categoryId: Int?,
        difficulty: String?,
        type: String
    ): OpenTdbResponse = OpenTdbResponse(
        responseCode = 0,
        results = listOf(
            TriviaQuestionDto(
                type = "multiple",
                difficulty = "easy",
                category = "Video Games",
                question = "What is the name of the plumber in Nintendo&#039;s most famous franchise?",
                correctAnswer = "Mario",
                incorrectAnswers = listOf("Toad", "Wario", "Luigi")
            ),
            TriviaQuestionDto(
                type = "multiple",
                difficulty = "easy",
                category = "Geography",
                question = "What is the largest ocean on Earth?",
                correctAnswer = "Pacific Ocean",
                incorrectAnswers = listOf("Atlantic Ocean", "Indian Ocean", "Arctic Ocean")
            )
        )
    )
}

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var testRepository: QuizRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        testRepository = QuizRepository(
            api = FakeOpenTdbApi(),
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testHtmlDecoder() {
        assertEquals("Nintendo's", HtmlDecoder.decode("Nintendo&#039;s"))
        assertEquals("\"Hello\"", HtmlDecoder.decode("&quot;Hello&quot;"))
        assertEquals("Tom & Jerry", HtmlDecoder.decode("Tom &amp; Jerry"))
        assertEquals("Pokémon", HtmlDecoder.decode("Pok&eacute;mon"))
    }

    @Test
    fun testInitialState() {
        val viewModel = QuizViewModel(repository = testRepository)
        val state = viewModel.uiState.value

        assertEquals(ScreenState.SETUP, state.currentScreen)
        assertEquals(5, state.questionCount)
        assertEquals(15, state.timeLimitSeconds)
        assertEquals(Difficulty.EASY, state.selectedDifficulty)
        assertFalse(state.isDarkTheme)
    }

    @Test
    fun testThemeToggle() {
        val viewModel = QuizViewModel(repository = testRepository)
        assertFalse(viewModel.uiState.value.isDarkTheme)

        viewModel.toggleTheme()
        assertTrue(viewModel.uiState.value.isDarkTheme)

        viewModel.toggleTheme()
        assertFalse(viewModel.uiState.value.isDarkTheme)
    }

    @Test
    fun testDifficultySelection() {
        val viewModel = QuizViewModel(repository = testRepository)
        viewModel.selectDifficulty(Difficulty.HARD)
        assertEquals(Difficulty.HARD, viewModel.uiState.value.selectedDifficulty)

        viewModel.selectDifficulty(Difficulty.MEDIUM)
        assertEquals(Difficulty.MEDIUM, viewModel.uiState.value.selectedDifficulty)
    }

    @Test
    fun testQuestionCountControls() {
        val viewModel = QuizViewModel(repository = testRepository)
        assertEquals(5, viewModel.uiState.value.questionCount)

        viewModel.incrementQuestionCount()
        assertEquals(6, viewModel.uiState.value.questionCount)

        viewModel.decrementQuestionCount()
        viewModel.decrementQuestionCount()
        assertEquals(4, viewModel.uiState.value.questionCount)

        // Test lower bound
        repeat(10) { viewModel.decrementQuestionCount() }
        assertEquals(1, viewModel.uiState.value.questionCount)
    }

    @Test
    fun testTimeLimitSelection() {
        val viewModel = QuizViewModel(repository = testRepository)
        viewModel.selectTimeLimit(30)
        assertEquals(30, viewModel.uiState.value.timeLimitSeconds)
    }

    @Test
    fun testCategorySelection() {
        val viewModel = QuizViewModel(repository = testRepository)
        val cat = TriviaCategory(15, "Video Games")
        viewModel.selectCategory(cat)
        assertEquals(cat, viewModel.uiState.value.selectedCategory)

        viewModel.selectCategory(null)
        assertEquals(null, viewModel.uiState.value.selectedCategory)
    }

    @Test
    fun testStartQuizAndSelectAnswer() = runTest {
        val viewModel = QuizViewModel(repository = testRepository)
        viewModel.startQuiz()
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals(ScreenState.ACTIVE_QUIZ, state.currentScreen)
        assertTrue(state.questions.isNotEmpty())
        assertEquals(0, state.currentQuestionIndex)
        assertEquals(0, state.currentScore)

        val firstQuestion = state.currentQuestion
        assertNotNull(firstQuestion)
        // Verify question decoded correctly
        assertEquals("What is the name of the plumber in Nintendo's most famous franchise?", firstQuestion!!.questionText)

        // Select the correct answer
        val correctOption = firstQuestion.correctAnswer
        val optionIndex = firstQuestion.options.indexOf(correctOption)
        viewModel.selectOption(optionIndex, correctOption)

        advanceTimeBy(1000)
        runCurrent()

        // Verify score incremented and moved to question 2
        assertEquals(1, viewModel.uiState.value.currentScore)
        assertEquals(1, viewModel.uiState.value.currentQuestionIndex)

        // Select answer for question 2 to finish quiz
        val secondQuestion = viewModel.uiState.value.currentQuestion
        assertNotNull(secondQuestion)
        viewModel.selectOption(0, "Wrong Answer")

        advanceTimeBy(1000)
        runCurrent()

        // Quiz finishes and reaches RESULTS
        assertEquals(ScreenState.RESULTS, viewModel.uiState.value.currentScreen)
        assertEquals(2, viewModel.uiState.value.totalCount)
        assertEquals(1, viewModel.uiState.value.correctCount)
        assertEquals(1, viewModel.uiState.value.missedCount)
        assertEquals(50, viewModel.uiState.value.scorePercentage)

        // Test play again
        viewModel.playAgain()
        assertEquals(ScreenState.SETUP, viewModel.uiState.value.currentScreen)
    }

    @Test
    fun testTimerCountdownAndExpiration() = runTest {
        val viewModel = QuizViewModel(repository = testRepository)
        viewModel.selectTimeLimit(10)
        viewModel.startQuiz()
        runCurrent()

        assertEquals(10, viewModel.uiState.value.timeRemainingSeconds)

        // Advance 1 second at a time
        repeat(5) {
            advanceTimeBy(1000)
            runCurrent()
        }
        assertEquals(5, viewModel.uiState.value.timeRemainingSeconds)

        // Advance remaining 5 seconds
        repeat(5) {
            advanceTimeBy(1000)
            runCurrent()
        }
        assertEquals(0, viewModel.uiState.value.timeRemainingSeconds)

        // Advance time for answer transition delay (800ms)
        advanceTimeBy(1000)
        runCurrent()

        // Question 1 should be recorded as timed out / missed, and moved to question 2
        assertEquals(1, viewModel.uiState.value.answersList.size)
        val answer = viewModel.uiState.value.answersList[0]
        assertTrue(answer.isTimedOut)
        assertFalse(answer.isCorrect)
        assertEquals(1, viewModel.uiState.value.currentQuestionIndex)
    }

    @Test
    fun testQuizUiStateMetricsCalculation() {
        val question1 = QuizQuestion(
            id = "1",
            category = "Video Games",
            difficulty = Difficulty.EASY,
            questionText = "Question 1",
            correctAnswer = "A",
            incorrectAnswers = listOf("B", "C", "D"),
            options = listOf("A", "B", "C", "D")
        )
        val question2 = QuizQuestion(
            id = "2",
            category = "Video Games",
            difficulty = Difficulty.EASY,
            questionText = "Question 2",
            correctAnswer = "B",
            incorrectAnswers = listOf("A", "C", "D"),
            options = listOf("A", "B", "C", "D")
        )

        val answers = listOf(
            UserQuestionAnswer(question = question1, selectedAnswer = "A", isCorrect = true),
            UserQuestionAnswer(question = question2, selectedAnswer = "C", isCorrect = false)
        )

        val state = QuizUiState(
            answersList = answers,
            questions = listOf(question1, question2)
        )

        assertEquals(1, state.correctCount)
        assertEquals(1, state.missedCount)
        assertEquals(2, state.totalCount)
        assertEquals(50, state.scorePercentage)
        assertEquals("Decent effort. Room for improvement.", state.performanceMessage)
    }
}
