package com.icha.brainquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class Question(
    val prompt: String,
    val choices: List<String>,
    val answer: Int
)

private val quizQuestions = listOf(
    Question("Which planet is known as the Red Planet?", listOf("Venus", "Mars", "Jupiter", "Mercury"), 1),
    Question("What is 12 × 8?", listOf("86", "92", "96", "108"), 2),
    Question("What is the capital of Nigeria?", listOf("Lagos", "Kano", "Abuja", "Ibadan"), 2),
    Question("Which gas do plants absorb during photosynthesis?", listOf("Oxygen", "Carbon dioxide", "Nitrogen", "Hydrogen"), 1),
    Question("Which is the largest ocean on Earth?", listOf("Atlantic", "Indian", "Arctic", "Pacific"), 3)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IchaQuizApp() }
    }
}

@Composable
private fun IchaQuizApp() {
    var current by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var finished by remember { mutableStateOf(false) }
    val submittedAnswers = remember { mutableStateListOf<Int>() }

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("ICHA Brain Quiz", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Learn something new every day", style = MaterialTheme.typography.bodyLarge)

                if (finished) {
                    Text("Quiz completed!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Your score: $score out of ${quizQuestions.size}", style = MaterialTheme.typography.titleLarge)
                    Text("Passed: $score  •  Failed: ${quizQuestions.size - score}", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider()
                    Text("Your answer review", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    quizQuestions.forEachIndexed { index, question ->
                        val userAnswer = submittedAnswers.getOrElse(index) { -1 }
                        val passed = userAnswer == question.answer
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (passed) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Question ${index + 1}: ${if (passed) "PASSED" else "FAILED"}", fontWeight = FontWeight.Bold)
                                Text(question.prompt)
                                Text("Your answer: ${question.choices.getOrElse(userAnswer) { "Not answered" }}")
                                if (!passed) {
                                    Text("Correct answer: ${question.choices[question.answer]}", fontWeight = FontWeight.SemiBold)
                                } else {
                                    Text("Correct answer: ${question.choices[question.answer]}")
                                }
                            }
                        }
                    }
                    Button(onClick = {
                        current = 0
                        score = 0
                        selected = -1
                        submittedAnswers.clear()
                        finished = false
                    }, modifier = Modifier.fillMaxWidth()) { Text("Play again") }
                } else {
                    val question = quizQuestions[current]
                    Text("Question ${current + 1} of ${quizQuestions.size}", style = MaterialTheme.typography.titleMedium)
                    LinearProgressIndicator(progress = { (current + 1).toFloat() / quizQuestions.size }, modifier = Modifier.fillMaxWidth())
                    Text(question.prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    question.choices.forEachIndexed { index, choice ->
                        OutlinedButton(
                            onClick = { selected = index },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected == index) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                            )
                        ) { Text(choice) }
                    }
                    Button(
                        onClick = {
                            submittedAnswers.add(selected)
                            if (selected == question.answer) score++
                            if (current == quizQuestions.lastIndex) finished = true
                            else current++
                            selected = -1
                        },
                        enabled = selected >= 0,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (current == quizQuestions.lastIndex) "Finish quiz" else "Next question") }
                }
                Text("Offline quiz • No ads • No account required", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
