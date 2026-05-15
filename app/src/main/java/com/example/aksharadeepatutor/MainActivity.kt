package com.example.aksharadeepatutor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.aksharadeepatutor.model.AppDatabase
import com.example.aksharadeepatutor.model.Chapter
import com.example.aksharadeepatutor.model.ChapterEntity
import com.example.aksharadeepatutor.model.Subject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        scheduleDailyReminder()

        setContent {

            MaterialTheme {

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {

                    val subjects = listOf(
                        Subject(
                            "Science",
                            listOf(
                                Chapter("Electricity"),
                                Chapter("Human Eye"),
                                Chapter("Chemical Reactions")
                            )
                        ),

                        Subject(
                            "Mathematics",
                            listOf(
                                Chapter("Trigonometry"),
                                Chapter("Probability"),
                                Chapter("Statistics")
                            )
                        ),

                        Subject(
                            "Social Science",
                            listOf(
                                Chapter("Indian Constitution"),
                                Chapter("Economics"),
                                Chapter("Geography")
                            )
                        )
                    )

                    var selectedScreen by remember {
                        mutableStateOf("quiz")
                    }

                    var scienceScore by remember {
                        mutableStateOf(80f)
                    }

                    var mathScore by remember {
                        mutableStateOf(60f)
                    }

                    var socialScore by remember {
                        mutableStateOf(70f)
                    }

                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        Box(
                            modifier = Modifier.weight(1f)
                        ) {

                            when (selectedScreen) {

                                "quiz" -> {
                                    QuizScreen(
                                        onQuizFinished = { score ->
                                            mathScore = score
                                        }
                                    )
                                }

                                "syllabus" -> {
                                    SyllabusScreen(subjects)
                                }

                                "chart" -> {
                                    StrengthChartScreen(
                                        scienceScore = scienceScore,
                                        mathScore = mathScore,
                                        socialScore = socialScore
                                    )
                                }

                                "goal" -> {
                                    DailyGoalScreen()
                                }
                            }
                        }

                        NavigationBar {

                            NavigationBarItem(
                                selected = selectedScreen == "quiz",
                                onClick = {
                                    selectedScreen = "quiz"
                                },
                                icon = {
                                    Text("📝")
                                },
                                label = {
                                    Text("Quiz")
                                }
                            )

                            NavigationBarItem(
                                selected = selectedScreen == "syllabus",
                                onClick = {
                                    selectedScreen = "syllabus"
                                },
                                icon = {
                                    Text("📚")
                                },
                                label = {
                                    Text("Syllabus")
                                }
                            )

                            NavigationBarItem(
                                selected = selectedScreen == "chart",
                                onClick = {
                                    selectedScreen = "chart"
                                },
                                icon = {
                                    Text("📊")
                                },
                                label = {
                                    Text("Chart")
                                }
                            )

                            NavigationBarItem(
                                selected = selectedScreen == "goal",
                                onClick = {
                                    selectedScreen = "goal"
                                },
                                icon = {
                                    Text("🎯")
                                },
                                label = {
                                    Text("Goal")
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun scheduleDailyReminder() {

        val request =
            PeriodicWorkRequestBuilder<ReminderWorker>(
                24,
                TimeUnit.HOURS
            ).build()

        WorkManager
            .getInstance(this)
            .enqueueUniquePeriodicWork(
                "daily_goal_reminder",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
    }
}

@Composable
fun SyllabusScreen(subjects: List<Subject>) {

    LazyColumn(
        modifier = Modifier.padding(16.dp)
    ) {

        items(subjects) { subject ->

            Text(
                text = subject.subjectName,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            var completedCount by remember {
                mutableStateOf(
                    subject.chapters.count { it.completed }
                )
            }

            val context = LocalContext.current

            val database = AppDatabase.getDatabase(context)

            val dao = database.chapterDao()

            val totalChapters = subject.chapters.size

            val progress =
                completedCount.toFloat() / totalChapters.toFloat()

            LinearProgressIndicator(
                progress = {
                    progress
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text =
                    "$completedCount/$totalChapters Chapters Completed"
            )

            Spacer(modifier = Modifier.height(12.dp))

            subject.chapters.forEach { chapter ->

                var checked by remember {
                    mutableStateOf(chapter.completed)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text = chapter.chapterName
                    )

                    Checkbox(
                        checked = checked,
                        onCheckedChange = {

                            checked = it

                            if (it) {
                                completedCount++
                            } else {
                                completedCount--
                            }

                            CoroutineScope(
                                Dispatchers.IO
                            ).launch {

                                dao.insertChapter(
                                    ChapterEntity(
                                        chapterName =
                                            chapter.chapterName,

                                        subjectName =
                                            subject.subjectName,

                                        completed = checked,

                                        score = chapter.score
                                    )
                                )
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun DailyGoalScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Text(
            text = "Today's Goal",
            style =
                MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Complete at least 1 topic today",
            style =
                MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        LinearProgressIndicator(
            progress = {
                0.4f
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text =
                "Stay consistent. Small progress every day matters!"
        )
    }
}