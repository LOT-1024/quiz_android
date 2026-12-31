package com.example.quiztest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quiztest.ui.QuizViewModel
import com.example.quiztest.ui.ScreenState
import com.example.quiztest.ui.components.HeaderBar
import com.example.quiztest.ui.screens.ActiveQuizScreen
import com.example.quiztest.ui.screens.ResultsScreen
import com.example.quiztest.ui.screens.SetupScreen
import com.example.quiztest.ui.theme.DarkBackground
import com.example.quiztest.ui.theme.LightBackground
import com.example.quiztest.ui.theme.QuiztestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizApp()
        }
    }
}

@Composable
fun QuizApp(
    viewModel: QuizViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    QuiztestTheme(darkTheme = state.isDarkTheme) {
        val outerBackground = if (state.isDarkTheme) DarkBackground else LightBackground

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(outerBackground)
                .safeDrawingPadding()
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Persistent Header with Title, Brand square, and Light/Dark toggle
                HeaderBar(
                    isDarkTheme = state.isDarkTheme,
                    onToggleTheme = viewModel::toggleTheme
                )

                // Screens
                AnimatedContent(
                    targetState = state.currentScreen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_transition",
                    modifier = Modifier.weight(1f)
                ) { screen ->
                    when (screen) {
                        ScreenState.SETUP, ScreenState.LOADING -> {
                            SetupScreen(
                                state = state,
                                onSelectCategory = viewModel::selectCategory,
                                onSelectDifficulty = viewModel::selectDifficulty,
                                onIncrementQuestions = viewModel::incrementQuestionCount,
                                onDecrementQuestions = viewModel::decrementQuestionCount,
                                onSelectTimeLimit = viewModel::selectTimeLimit,
                                onStartQuiz = viewModel::startQuiz,
                                onRefreshCategories = viewModel::refreshCategoriesIfNeeded
                            )
                        }
                        ScreenState.ACTIVE_QUIZ -> {
                            ActiveQuizScreen(
                                state = state,
                                onSelectOption = viewModel::selectOption
                            )
                        }
                        ScreenState.RESULTS -> {
                            ResultsScreen(
                                state = state,
                                onPlayAgain = viewModel::playAgain
                            )
                        }
                    }
                }
            }
        }
    }
}
