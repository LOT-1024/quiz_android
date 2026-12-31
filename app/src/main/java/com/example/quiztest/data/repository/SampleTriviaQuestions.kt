package com.example.quiztest.data.repository

import com.example.quiztest.data.model.Difficulty
import com.example.quiztest.data.model.QuizQuestion
import com.example.quiztest.data.model.TriviaCategory

object SampleTriviaQuestions {

    val defaultCategories: List<TriviaCategory> = listOf(
        TriviaCategory(9, "General Knowledge"),
        TriviaCategory(15, "Entertainment: Video Games"),
        TriviaCategory(17, "Science & Nature"),
        TriviaCategory(22, "Geography"),
        TriviaCategory(23, "History"),
        TriviaCategory(25, "Art"),
        TriviaCategory(20, "Mythology")
    )

    val sampleQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "sample_1",
            category = "Video Games",
            difficulty = Difficulty.EASY,
            questionText = "What is the name of the plumber in Nintendo's most famous franchise?",
            correctAnswer = "Mario",
            incorrectAnswers = listOf("Toad", "Wario", "Luigi"),
            options = listOf("Toad", "Mario", "Wario", "Luigi")
        ),
        QuizQuestion(
            id = "sample_2",
            category = "Geography",
            difficulty = Difficulty.EASY,
            questionText = "What is the largest ocean on Earth?",
            correctAnswer = "Pacific Ocean",
            incorrectAnswers = listOf("Atlantic Ocean", "Indian Ocean", "Arctic Ocean"),
            options = listOf("Atlantic Ocean", "Pacific Ocean", "Indian Ocean", "Arctic Ocean")
        ),
        QuizQuestion(
            id = "sample_3",
            category = "Geography",
            difficulty = Difficulty.MEDIUM,
            questionText = "What is the longest river in the world?",
            correctAnswer = "Nile",
            incorrectAnswers = listOf("Amazon", "Yangtze", "Mississippi"),
            options = listOf("Amazon", "Nile", "Yangtze", "Mississippi")
        ),
        QuizQuestion(
            id = "sample_4",
            category = "History",
            difficulty = Difficulty.MEDIUM,
            questionText = "In which year did World War II end?",
            correctAnswer = "1945",
            incorrectAnswers = listOf("1944", "1939", "1946"),
            options = listOf("1944", "1945", "1939", "1946")
        ),
        QuizQuestion(
            id = "sample_5",
            category = "General Knowledge",
            difficulty = Difficulty.EASY,
            questionText = "How many days are there in a leap year?",
            correctAnswer = "366",
            incorrectAnswers = listOf("365", "364", "367"),
            options = listOf("365", "366", "364", "367")
        ),
        QuizQuestion(
            id = "sample_6",
            category = "Science",
            difficulty = Difficulty.EASY,
            questionText = "Which planet is known as the Red Planet?",
            correctAnswer = "Mars",
            incorrectAnswers = listOf("Venus", "Jupiter", "Saturn"),
            options = listOf("Venus", "Mars", "Jupiter", "Saturn")
        ),
        QuizQuestion(
            id = "sample_7",
            category = "Art",
            difficulty = Difficulty.EASY,
            questionText = "Who painted the Mona Lisa?",
            correctAnswer = "Leonardo da Vinci",
            incorrectAnswers = listOf("Pablo Picasso", "Vincent van Gogh", "Claude Monet"),
            options = listOf("Pablo Picasso", "Leonardo da Vinci", "Vincent van Gogh", "Claude Monet")
        ),
        QuizQuestion(
            id = "sample_8",
            category = "Science",
            difficulty = Difficulty.EASY,
            questionText = "What chemical element does 'O' represent on the periodic table?",
            correctAnswer = "Oxygen",
            incorrectAnswers = listOf("Gold", "Osmium", "Ozone"),
            options = listOf("Gold", "Oxygen", "Osmium", "Ozone")
        ),
        QuizQuestion(
            id = "sample_9",
            category = "Geography",
            difficulty = Difficulty.HARD,
            questionText = "What is the capital city of Australia?",
            correctAnswer = "Canberra",
            incorrectAnswers = listOf("Sydney", "Melbourne", "Brisbane"),
            options = listOf("Sydney", "Melbourne", "Canberra", "Brisbane")
        ),
        QuizQuestion(
            id = "sample_10",
            category = "Mythology",
            difficulty = Difficulty.MEDIUM,
            questionText = "In Greek mythology, who is the god of the sea?",
            correctAnswer = "Poseidon",
            incorrectAnswers = listOf("Zeus", "Hades", "Apollo"),
            options = listOf("Zeus", "Poseidon", "Hades", "Apollo")
        )
    )
}
