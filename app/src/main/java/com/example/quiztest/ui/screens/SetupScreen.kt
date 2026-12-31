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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.quiztest.data.model.TriviaCategory
import com.example.quiztest.ui.QuizUiState
import com.example.quiztest.ui.theme.QuiztestTheme

@Composable
fun SetupScreen(
    state: QuizUiState,
    onSelectCategory: (TriviaCategory?) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onIncrementQuestions: () -> Unit,
    onDecrementQuestions: () -> Unit,
    onSelectTimeLimit: (Int) -> Unit,
    onStartQuiz: () -> Unit,
    onRefreshCategories: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = state.isDarkTheme
    val cardBackground = if (isDark) Color(0xFF1B1E26) else Color(0xFFFFFFFF)
    val cardBorder = if (isDark) Color(0xFF2B303B) else Color(0xFFE5E7EB)
    val textPrimary = if (isDark) Color(0xFFFFFFFF) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val controlBorder = if (isDark) Color(0xFF333846) else Color(0xFFE2E8F0)
    val controlBackground = if (isDark) Color(0xFF222631) else Color(0xFFFFFFFF)
    val crimsonRed = Color(0xFFC51E2B)

    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var timeDropdownExpanded by remember { mutableStateOf(false) }

    val timeOptions = listOf(10, 15, 20, 30, 45, 60)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Main Setup Card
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
                // Title
                Text(
                    text = "Set the board.",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Pick a category, a difficulty, and how many questions you're up for.",
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = textSecondary
                )

                Spacer(modifier = Modifier.height(26.dp))

                // CATEGORY SECTION
                Text(
                    text = "CATEGORY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                    color = textSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, controlBorder, RoundedCornerShape(10.dp))
                        .background(controlBackground)
                        .clickable {
                            onRefreshCategories()
                            categoryDropdownExpanded = true
                        }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.selectedCategory?.name ?: "All Categories",
                            fontSize = 15.sp,
                            color = textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "▼",
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                    }

                    DropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false },
                        modifier = Modifier
                            .background(cardBackground)
                            .border(1.dp, controlBorder)
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Categories", color = textPrimary) },
                            onClick = {
                                onSelectCategory(null)
                                categoryDropdownExpanded = false
                            }
                        )
                        state.categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name, color = textPrimary) },
                                onClick = {
                                    onSelectCategory(category)
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // DIFFICULTY SECTION
                Text(
                    text = "DIFFICULTY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                    color = textSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Row 1: Any, Easy
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DifficultyButton(
                            difficulty = Difficulty.ANY,
                            isSelected = state.selectedDifficulty == Difficulty.ANY,
                            crimsonRed = crimsonRed,
                            controlBorder = controlBorder,
                            controlBackground = controlBackground,
                            textPrimary = textPrimary,
                            onClick = { onSelectDifficulty(Difficulty.ANY) },
                            modifier = Modifier.weight(1f)
                        )
                        DifficultyButton(
                            difficulty = Difficulty.EASY,
                            isSelected = state.selectedDifficulty == Difficulty.EASY,
                            crimsonRed = crimsonRed,
                            controlBorder = controlBorder,
                            controlBackground = controlBackground,
                            textPrimary = textPrimary,
                            onClick = { onSelectDifficulty(Difficulty.EASY) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 2: Medium, Hard
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DifficultyButton(
                            difficulty = Difficulty.MEDIUM,
                            isSelected = state.selectedDifficulty == Difficulty.MEDIUM,
                            crimsonRed = crimsonRed,
                            controlBorder = controlBorder,
                            controlBackground = controlBackground,
                            textPrimary = textPrimary,
                            onClick = { onSelectDifficulty(Difficulty.MEDIUM) },
                            modifier = Modifier.weight(1f)
                        )
                        DifficultyButton(
                            difficulty = Difficulty.HARD,
                            isSelected = state.selectedDifficulty == Difficulty.HARD,
                            crimsonRed = crimsonRed,
                            controlBorder = controlBorder,
                            controlBackground = controlBackground,
                            textPrimary = textPrimary,
                            onClick = { onSelectDifficulty(Difficulty.HARD) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // NUMBER OF QUESTIONS
                Text(
                    text = "NUMBER OF QUESTIONS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                    color = textSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Decrement Button
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, controlBorder, RoundedCornerShape(10.dp))
                            .background(controlBackground)
                            .clickable(onClick = onDecrementQuestions),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "—",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Count Display
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, controlBorder, RoundedCornerShape(10.dp))
                            .background(controlBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${state.questionCount}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Increment Button
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, controlBorder, RoundedCornerShape(10.dp))
                            .background(controlBackground)
                            .clickable(onClick = onIncrementQuestions),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // TIME PER QUESTION
                Text(
                    text = "TIME PER QUESTION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                    color = textSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, controlBorder, RoundedCornerShape(10.dp))
                        .background(controlBackground)
                        .clickable { timeDropdownExpanded = true }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${state.timeLimitSeconds} seconds",
                            fontSize = 15.sp,
                            color = textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "▼",
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                    }

                    DropdownMenu(
                        expanded = timeDropdownExpanded,
                        onDismissRequest = { timeDropdownExpanded = false },
                        modifier = Modifier
                            .background(cardBackground)
                            .border(1.dp, controlBorder)
                    ) {
                        timeOptions.forEach { seconds ->
                            DropdownMenuItem(
                                text = { Text("$seconds seconds", color = textPrimary) },
                                onClick = {
                                    onSelectTimeLimit(seconds)
                                    timeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Error Message if any
                if (state.errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = state.errorMessage,
                        fontSize = 13.sp,
                        color = crimsonRed,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Start Quiz Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(crimsonRed)
                        .clickable(enabled = !state.isStartingQuiz, onClick = onStartQuiz),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isStartingQuiz) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Start quiz",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "▶",
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Footer note matching the design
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
private fun DifficultyButton(
    difficulty: Difficulty,
    isSelected: Boolean,
    crimsonRed: Color,
    controlBorder: Color,
    controlBackground: Color,
    textPrimary: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (isSelected) {
                    Modifier.background(crimsonRed)
                } else {
                    Modifier
                        .border(1.dp, controlBorder, RoundedCornerShape(10.dp))
                        .background(controlBackground)
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = difficulty.label,
            fontSize = 15.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else textPrimary
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SetupScreenLightPreview() {
    QuiztestTheme(darkTheme = false) {
        SetupScreen(
            state = QuizUiState(),
            onSelectCategory = {},
            onSelectDifficulty = {},
            onIncrementQuestions = {},
            onDecrementQuestions = {},
            onSelectTimeLimit = {},
            onStartQuiz = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111317)
@Composable
private fun SetupScreenDarkPreview() {
    QuiztestTheme(darkTheme = true) {
        SetupScreen(
            state = QuizUiState(isDarkTheme = true),
            onSelectCategory = {},
            onSelectDifficulty = {},
            onIncrementQuestions = {},
            onDecrementQuestions = {},
            onSelectTimeLimit = {},
            onStartQuiz = {}
        )
    }
}
