package com.example.quiztest.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quiztest.data.model.Difficulty
import com.example.quiztest.data.model.QuizQuestion
import com.example.quiztest.ui.QuizUiState
import com.example.quiztest.ui.theme.QuiztestTheme

@Composable
fun ActiveQuizScreen(
    state: QuizUiState,
    onSelectOption: (index: Int, optionText: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = state.isDarkTheme
    val cardBackground = if (isDark) Color(0xFF1B1E26) else Color(0xFFFFFFFF)
    val cardBorder = if (isDark) Color(0xFF2B303B) else Color(0xFFE5E7EB)
    val textPrimary = if (isDark) Color(0xFFFFFFFF) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF8E95A5)
    val optionBackground = if (isDark) Color(0xFF22262F) else Color(0xFFF1F3F5)
    val optionBorderDefault = if (isDark) Color(0xFF2B303B) else Color(0xFFE5E7EB)
    val trackColor = if (isDark) Color(0xFF2A2E39) else Color(0xFFE5E7EB)
    val crimsonRed = Color(0xFFC51E2B)

    val currentQuestion = state.currentQuestion ?: return
    val questionNumber = state.currentQuestionIndex + 1
    val totalQuestions = state.questions.size

    val animatedProgress by animateFloatAsState(
        targetValue = if (totalQuestions > 0) questionNumber.toFloat() / totalQuestions.toFloat() else 0f,
        label = "quiz_progress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Main Question Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
                .background(cardBackground)
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Header with Progress and Circular Timer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "QUESTION $questionNumber / $totalQuestions",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = textSecondary
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "SCORE ${state.currentScore}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = textSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Custom Progress Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(trackColor)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedProgress)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(crimsonRed)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Circular Countdown Timer Badge
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, crimsonRed, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${state.timeRemainingSeconds}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Badges row: Category pill (solid red) + Difficulty pill (outlined)
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(crimsonRed)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = currentQuestion.category.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Difficulty Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .border(1.dp, optionBorderDefault, RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = currentQuestion.difficulty.label.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Question Text
                Text(
                    text = currentQuestion.questionText,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 29.sp,
                    color = textPrimary
                )

                Spacer(modifier = Modifier.height(26.dp))

                // Options List (A, B, C, D)
                val optionLetters = listOf("A", "B", "C", "D")
                currentQuestion.options.forEachIndexed { index, optionText ->
                    val letter = optionLetters.getOrElse(index) { "${index + 1}" }
                    val isSelected = state.selectedOptionIndex == index

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .border(2.dp, crimsonRed, RoundedCornerShape(12.dp))
                                        .background(cardBackground)
                                } else {
                                    Modifier.background(optionBackground)
                                }
                            )
                            .clickable(enabled = !state.isAnswerLocked) {
                                onSelectOption(index, optionText)
                            }
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = letter,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) crimsonRed else textSecondary
                            )
                            Spacer(modifier = Modifier.width(18.dp))
                            Text(
                                text = optionText,
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = textPrimary
                            )
                        }
                    }

                    if (index < currentQuestion.options.lastIndex) {
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Footer text
        Text(
            text = "Dummy question set • client-side only • no data leaves your browser",
            fontSize = 12.sp,
            color = textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun ActiveQuizScreenLightPreview() {
    QuiztestTheme(darkTheme = false) {
        val sampleQ = QuizQuestion(
            id = "1",
            category = "Video Games",
            difficulty = Difficulty.EASY,
            questionText = "What is the name of the plumber in Nintendo's most famous franchise?",
            correctAnswer = "Mario",
            incorrectAnswers = listOf("Toad", "Wario", "Luigi"),
            options = listOf("Toad", "Mario", "Wario", "Luigi")
        )
        ActiveQuizScreen(
            state = QuizUiState(
                questions = listOf(sampleQ),
                currentQuestionIndex = 0,
                currentScore = 0,
                timeRemainingSeconds = 14,
                selectedOptionIndex = 1
            ),
            onSelectOption = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111317)
@Composable
private fun ActiveQuizScreenDarkPreview() {
    QuiztestTheme(darkTheme = true) {
        val sampleQ = QuizQuestion(
            id = "1",
            category = "Video Games",
            difficulty = Difficulty.EASY,
            questionText = "What is the name of the plumber in Nintendo's most famous franchise?",
            correctAnswer = "Mario",
            incorrectAnswers = listOf("Toad", "Wario", "Luigi"),
            options = listOf("Toad", "Mario", "Wario", "Luigi")
        )
        ActiveQuizScreen(
            state = QuizUiState(
                isDarkTheme = true,
                questions = listOf(sampleQ),
                currentQuestionIndex = 0,
                currentScore = 0,
                timeRemainingSeconds = 14,
                selectedOptionIndex = 1
            ),
            onSelectOption = { _, _ -> }
        )
    }
}
