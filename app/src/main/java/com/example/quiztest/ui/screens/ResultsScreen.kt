package com.example.quiztest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.quiztest.data.model.UserQuestionAnswer
import com.example.quiztest.ui.QuizUiState
import com.example.quiztest.ui.theme.QuiztestTheme

@Composable
fun ResultsScreen(
    state: QuizUiState,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = state.isDarkTheme
    val cardBackground = if (isDark) Color(0xFF1B1E26) else Color(0xFFFFFFFF)
    val cardBorder = if (isDark) Color(0xFF2B303B) else Color(0xFFE5E7EB)
    val textPrimary = if (isDark) Color(0xFFFFFFFF) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val controlBorder = if (isDark) Color(0xFF2B303B) else Color(0xFFE5E7EB)
    val crimsonRed = Color(0xFFC51E2B)
    val orangeAmber = Color(0xFFF59E0B)

    // Flip boxes colors: dark boxes in light mode, white boxes in dark mode
    val flipBoxBackground = if (isDark) Color(0xFFFFFFFF) else Color(0xFF181A20)
    val flipBoxTextColor = if (isDark) Color(0xFF0F172A) else Color(0xFFFFFFFF)

    val percentageString = "${state.scorePercentage}%"
    val percentageChars = percentageString.toList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Main Results Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
                .background(cardBackground)
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Title
                Text(
                    text = "Board’s final.",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Subtitle
                Text(
                    text = "${state.totalCount} questions · ${state.timeLimitSeconds}s per question",
                    fontSize = 14.sp,
                    color = textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(26.dp))

                // Big Score Percentage Flip Display
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    percentageChars.forEach { char ->
                        Box(
                            modifier = Modifier
                                .size(width = 54.dp, height = 74.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(flipBoxBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char.toString(),
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Black,
                                color = flipBoxTextColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // 3 Stat Cards: Correct, Missed, Total
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Correct Card
                    StatBox(
                        value = "${state.correctCount}",
                        valueColor = crimsonRed,
                        label = "CORRECT",
                        labelColor = textSecondary,
                        borderColor = controlBorder,
                        modifier = Modifier.weight(1f)
                    )

                    // Missed Card
                    StatBox(
                        value = "${state.missedCount}",
                        valueColor = orangeAmber,
                        label = "MISSED",
                        labelColor = textSecondary,
                        borderColor = controlBorder,
                        modifier = Modifier.weight(1f)
                    )

                    // Total Card
                    StatBox(
                        value = "${state.totalCount}",
                        valueColor = textPrimary,
                        label = "TOTAL",
                        labelColor = textSecondary,
                        borderColor = controlBorder,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Performance Summary Message
                Text(
                    text = state.performanceMessage,
                    fontSize = 15.sp,
                    color = textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Play Again Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(crimsonRed)
                        .clickable(onClick = onPlayAgain),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Play again",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                HorizontalDivider(
                    color = controlBorder,
                    thickness = 1.dp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Review of All Answered Questions
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    state.answersList.forEachIndexed { index, answerRecord ->
                        val question = answerRecord.question
                        val qIndex = index + 1

                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Question Title
                            Text(
                                text = "$qIndex. ${question.questionText}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 22.sp,
                                color = textPrimary
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            if (answerRecord.isCorrect) {
                                // Correct answer
                                Text(
                                    text = "Your answer: ${answerRecord.selectedAnswer}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = crimsonRed
                                )
                            } else {
                                // Incorrect or timed out answer
                                val answerGiven = if (answerRecord.isTimedOut) "Timed out" else (answerRecord.selectedAnswer ?: "None")
                                Text(
                                    text = "Your answer: $answerGiven",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = orangeAmber
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Correct answer: ${question.correctAnswer}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = crimsonRed
                                )
                            }
                        }

                        if (index < state.answersList.lastIndex) {
                            HorizontalDivider(
                                color = controlBorder.copy(alpha = 0.6f),
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Footer note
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

@Composable
private fun StatBox(
    value: String,
    valueColor: Color,
    label: String,
    labelColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, borderColor, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = labelColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultsScreenLightPreview() {
    QuiztestTheme(darkTheme = false) {
        val q1 = QuizQuestion("1", "Video Games", Difficulty.EASY, "What is the name of the plumber in Nintendo's most famous franchise?", "Mario", listOf("Toad", "Wario", "Luigi"), listOf("Toad", "Mario", "Wario", "Luigi"))
        val q2 = QuizQuestion("2", "Geography", Difficulty.EASY, "What is the largest ocean on Earth?", "Pacific Ocean", listOf("Atlantic Ocean", "Indian Ocean", "Arctic Ocean"), listOf("Atlantic Ocean", "Pacific Ocean", "Indian Ocean", "Arctic Ocean"))
        val q3 = QuizQuestion("3", "Geography", Difficulty.MEDIUM, "What is the longest river in the world?", "Nile", listOf("Amazon", "Yangtze", "Mississippi"), listOf("Amazon", "Nile", "Yangtze", "Mississippi"))
        val q4 = QuizQuestion("4", "History", Difficulty.MEDIUM, "In which year did World War II end?", "1945", listOf("1944", "1939", "1946"), listOf("1944", "1945", "1939", "1946"))
        val q5 = QuizQuestion("5", "General Knowledge", Difficulty.EASY, "How many days are there in a leap year?", "366", listOf("365", "364", "367"), listOf("365", "366", "364", "367"))

        val answers = listOf(
            UserQuestionAnswer(q1, "Mario", true),
            UserQuestionAnswer(q2, "Pacific Ocean", true),
            UserQuestionAnswer(q3, "Amazon", false),
            UserQuestionAnswer(q4, "1944", false),
            UserQuestionAnswer(q5, "366", true)
        )

        ResultsScreen(
            state = QuizUiState(
                answersList = answers,
                questions = listOf(q1, q2, q3, q4, q5),
                timeLimitSeconds = 15
            ),
            onPlayAgain = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111317)
@Composable
private fun ResultsScreenDarkPreview() {
    QuiztestTheme(darkTheme = true) {
        val q1 = QuizQuestion("1", "Video Games", Difficulty.EASY, "What is the name of the plumber in Nintendo's most famous franchise?", "Mario", listOf("Toad", "Wario", "Luigi"), listOf("Toad", "Mario", "Wario", "Luigi"))
        val q2 = QuizQuestion("2", "Geography", Difficulty.EASY, "What is the largest ocean on Earth?", "Pacific Ocean", listOf("Atlantic Ocean", "Indian Ocean", "Arctic Ocean"), listOf("Atlantic Ocean", "Pacific Ocean", "Indian Ocean", "Arctic Ocean"))
        val q3 = QuizQuestion("3", "Geography", Difficulty.MEDIUM, "What is the longest river in the world?", "Nile", listOf("Amazon", "Yangtze", "Mississippi"), listOf("Amazon", "Nile", "Yangtze", "Mississippi"))
        val q4 = QuizQuestion("4", "History", Difficulty.MEDIUM, "In which year did World War II end?", "1945", listOf("1944", "1939", "1946"), listOf("1944", "1945", "1939", "1946"))
        val q5 = QuizQuestion("5", "General Knowledge", Difficulty.EASY, "How many days are there in a leap year?", "366", listOf("365", "364", "367"), listOf("365", "366", "364", "367"))

        val answers = listOf(
            UserQuestionAnswer(q1, "Mario", true),
            UserQuestionAnswer(q2, "Pacific Ocean", true),
            UserQuestionAnswer(q3, "Amazon", false),
            UserQuestionAnswer(q4, "1944", false),
            UserQuestionAnswer(q5, "366", true)
        )

        ResultsScreen(
            state = QuizUiState(
                isDarkTheme = true,
                answersList = answers,
                questions = listOf(q1, q2, q3, q4, q5),
                timeLimitSeconds = 15
            ),
            onPlayAgain = {}
        )
    }
}
