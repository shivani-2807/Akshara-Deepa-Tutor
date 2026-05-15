package com.example.aksharadeepatutor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswer: String
)

@Composable
fun QuizScreen(
    onQuizFinished: (Float) -> Unit
) {

    val questions = listOf(
        QuizQuestion(
            "What is 5 + 5?",
            listOf("8", "10", "12", "15"),
            "10"
        ),
        QuizQuestion(
            "Capital of India?",
            listOf("Delhi", "Mumbai", "Bangalore", "Chennai"),
            "Delhi"
        ),
        QuizQuestion(
            "2 x 6 = ?",
            listOf("10", "11", "12", "15"),
            "12"
        )
    )

    var currentQuestionIndex by remember {
        mutableStateOf(0)
    }

    var score by remember {
        mutableStateOf(0)
    }

    var selectedAnswer by remember {
        mutableStateOf("")
    }

    var quizFinished by remember {
        mutableStateOf(false)
    }

    val currentQuestion = questions[currentQuestionIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        if (!quizFinished) {

            Text(
                text = "Question ${currentQuestionIndex + 1}/${questions.size}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = currentQuestion.question,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(20.dp))

            currentQuestion.options.forEach { option ->

                Button(
                    onClick = {
                        selectedAnswer = option
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                ) {
                    Text(option)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {

                    if (selectedAnswer == currentQuestion.correctAnswer) {
                        score++
                    }

                    if (currentQuestionIndex < questions.size - 1) {
                        currentQuestionIndex++
                        selectedAnswer = ""
                    } else {
                        val finalScore =
                            (score.toFloat() / questions.size.toFloat()) * 100f

                        onQuizFinished(finalScore)
                        quizFinished = true
                    }
                },
                enabled = selectedAnswer.isNotEmpty()
            ) {
                Text("Next")
            }

        } else {

            Text(
                text = "Quiz Finished!",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Your Score: $score / ${questions.size}",
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}