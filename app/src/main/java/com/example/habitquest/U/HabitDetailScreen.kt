package com.example.habitquest.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.habitquest.R
import com.example.habitquest.data.HabitRecord
import com.example.habitquest.database.HabitDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import kotlinx.coroutines.delay
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween

@Composable
fun HabitDetailScreen(
    habitId: Int,
    habitDao: HabitDao,
    navController: NavController
) {

    var showXpAnimation by remember {
        mutableStateOf(false)
    }

    var completedToday by remember {
        mutableStateOf(false)
    }

    var records by remember {
        mutableStateOf<List<HabitRecord>>(emptyList())
    }

    var streakCount by remember {
        mutableStateOf(0)
    }

    var xp by remember {
        mutableStateOf(0)
    }

    var level by remember {
        mutableStateOf(1)
    }

    var badges by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var showLevelUp by remember {
        mutableStateOf(false)
    }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {

        records = withContext(Dispatchers.IO) {
            habitDao.getRecordsByHabit(habitId)
        }

        streakCount = calculateStreak(records)

        val habit = withContext(Dispatchers.IO) {
            habitDao.getHabitById(habitId)
        }

        xp = habit?.xp ?: 0
        level = calculateLevel(xp)

        badges = calculateBadges(
            records,
            streakCount,
            level
        )
    }

    val maxXp = when (level) {
        1 -> 50
        2 -> 150
        3 -> 300
        4 -> 500
        else -> 700
    }

    val progress = xp.toFloat() / maxXp.toFloat()

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(
            durationMillis = 800
        ),
        label = ""
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Image(
            painter = painterResource(R.drawable.background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(WindowInsets.systemBars.asPaddingValues())
                .padding(16.dp)
        ) {

            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7B5CFF)
                ),
                onClick = {
                    navController.popBackStack()
                }
            ) {
                Text("← 戻る")
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Black.copy(alpha = 0.35f)
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        Text(
                            "🔥 継続日数",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "$streakCount 日",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFFFB84D)
                        )
                    }
                }


            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Black.copy(alpha = 0.35f)
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "⭐ レベル・XP",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Black.copy(alpha = 0.20f)
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {

                            Text(
                                text = "⭐ Lv.$level",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )

                            AnimatedVisibility(
                                visible = showLevelUp,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {

                                Text(
                                    text = "🎉 LEVEL UP!!",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color(0xFFFFD966)
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp),
                                color = Color(0xFF6CE5FF),
                                trackColor = Color.White.copy(alpha = 0.15f)
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "$xp / $maxXp XP",
                                color = Color.LightGray
                            )

                            AnimatedVisibility(
                                visible = showXpAnimation,
                                enter = fadeIn(),
                                exit = fadeOut() + slideOutVertically(
                                    targetOffsetY = { -80 }
                                )
                            ) {

                                Text(
                                    text = "+10 XP ✨",
                                    color = Color(0xFFFFD966),
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.displaySmall
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Black.copy(alpha = 0.35f)
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "🏆 獲得バッジ",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    badges.forEach { badge ->

                        Text(
                            text = badge,
                            color = Color(0xFFFFD966),
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7B5CFF)
                ),
                onClick = {

                    val today = LocalDate.now().toString()

                    scope.launch {

                        val existingRecord = withContext(Dispatchers.IO) {
                            habitDao.getRecordByDate(
                                habitId = habitId,
                                date = today
                            )
                        }

                        if (existingRecord == null) {

                            withContext(Dispatchers.IO) {
                                habitDao.insertRecord(
                                    HabitRecord(
                                        habitId = habitId,
                                        date = today
                                    )
                                )
                            }

                            withContext(Dispatchers.IO) {
                                habitDao.addXp(
                                    habitId = habitId,
                                    amount = 10
                                )
                            }

                            records = withContext(Dispatchers.IO) {
                                habitDao.getRecordsByHabit(habitId)
                            }

                            streakCount = calculateStreak(records)

                            completedToday = true

                            val updatedHabit = withContext(Dispatchers.IO) {
                                habitDao.getHabitById(habitId)
                            }

                            val oldLevel = level
                            xp = updatedHabit?.xp ?: 0
                            level = calculateLevel(xp)

                            if (level > oldLevel) {
                                showLevelUp = true

                                delay(2000)

                                showLevelUp = false
                            }

                            badges = calculateBadges(
                                records,
                                streakCount,
                                level
                            )

                            showXpAnimation = true

                            delay(1500)

                            showXpAnimation = false
                        }
                    }
                }
            ) {
                Text("今日達成")
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            if (completedToday) {
                Text("✅ 今日の達成を記録しました")
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Black.copy(alpha = 0.35f)
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "📅 達成履歴",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    records.forEach { record ->

                        Text(
                            text = record.date,
                            color = Color.LightGray
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}

fun calculateStreak(records: List<HabitRecord>): Int {

    if (records.isEmpty()) return 0

    val dates = records
        .map { LocalDate.parse(it.date) }
        .toSet()

    var streak = 0
    var currentDate = LocalDate.now()

    while (dates.contains(currentDate)) {
        streak++
        currentDate = currentDate.minusDays(1)
    }

    return streak
}

fun calculateBadges(
    records: List<HabitRecord>,
    streakCount: Int,
    level: Int
): List<String> {

    val result = mutableListOf<String>()

    if (records.isNotEmpty()) {
        result.add("🏅 初達成")
    }

    if (streakCount >= 7) {
        result.add("🏅 7日継続")
    }

    if (level >= 5) {
        result.add("🏅 Lv.5達成")
    }

    return result
}