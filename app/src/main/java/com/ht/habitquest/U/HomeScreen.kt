package com.ht.habitquest.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ht.habitquest.R
import com.ht.habitquest.data.Habit
import com.ht.habitquest.database.HabitDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween

@Composable
fun HomeScreen(
    habitDao: HabitDao,
    navController: NavController
) {

    var habitName by remember {
        mutableStateOf("")
    }

    var totalXp by remember {
        mutableStateOf(0)
    }

    var title by remember {
        mutableStateOf("👶 習慣初心者")
    }

    val habits = remember {
        mutableStateListOf<Habit>()
    }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {

        val savedHabits = withContext(Dispatchers.IO) {
            habitDao.getAllHabits()
        }

        habits.clear()
        habits.addAll(savedHabits)

        totalXp = savedHabits.sumOf { it.xp }

        title = calculateTitle(totalXp)
    }

    val maxTotalXp = when {
        totalXp >= 450 -> 1000
        totalXp >= 350 -> 450
        totalXp >= 250 -> 350
        totalXp >= 150 -> 250
        totalXp >= 100 -> 150
        totalXp >= 40 -> 100
        else -> 40
    }

    val totalProgress = totalXp.toFloat() / maxTotalXp.toFloat()

    val animatedTotalProgress by animateFloatAsState(
        targetValue = totalProgress,
        animationSpec = tween(
            durationMillis = 1000
        ),
        label = ""
    )

    val totalLevel = calculateLevel(totalXp)

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Image(
            painter = painterResource(
                id = R.drawable.background
            ),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.12f)
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "⚔️ 習慣一覧",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )

                    Text(
                        text = " Lv.$totalLevel",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "⭐ Total XP",
                        color = Color(0xFF7FD8FF)
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "$totalXp XP",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF6CE5FF)
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.15f))
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedTotalProgress)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF7B5CFF),   // 紫
                                            Color(0xFF6CE5FF),   // 水色
                                            Color(0xFFFFD966)    // 金色
                                        )
                                    )
                                )
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "$totalXp / $maxTotalXp XP",
                        color = Color(0xFF4FC3F7)
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            OutlinedTextField(
                value = habitName,
                onValueChange = {
                    habitName = it
                },
                label = {
                    Text("習慣名")
                }
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7B5CFF)
                ),
                onClick = {

                    if (habitName.isNotBlank()) {

                        val newHabit = Habit(
                            name = habitName
                        )

                        habits.add(newHabit)

                        scope.launch {

                            habitDao.insertHabit(newHabit)

                        }

                        habitName = ""
                    }
                }
            ) {
                Text("習慣追加")
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            LazyColumn {

                items(habits) { habit ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Black.copy(alpha = 0.35f)
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 8.dp
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Column(
                                modifier = Modifier.clickable {
                                    navController.navigate(
                                        "detail/${habit.id}"
                                    )
                                }
                            ) {

                                Text(
                                    text = "📖 ${habit.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )

                                Spacer(
                                    modifier = Modifier.height(6.dp)
                                )

                                Text(
                                    text = "Lv.${calculateHabitLevel(habit.xp)}",
                                    color = Color(0xFFC69BFF)
                                )

                                Text(
                                    text = "⭐ ${habit.xp} XP",
                                    color = Color(0xFF6CE5FF)
                                )
                            }

                            Button(
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFE35D6A)
                                ),
                                onClick = {

                                    scope.launch {

                                        withContext(Dispatchers.IO) {

                                            habitDao.deleteRecordsByHabit(
                                                habit.id
                                            )

                                            habitDao.deleteHabit(
                                                habit
                                            )
                                        }

                                        habits.remove(habit)
                                    }
                                }
                            ) {
                                Text("削除")
                            }
                        }
                    }
                }
            }
        }
    }
}

fun calculateTitle(totalXp: Int): String {

    return when {
        totalXp >= 450 -> "------習慣ノ神------"
        totalXp >= 350 -> "------伝説の習慣王------"
        totalXp >= 250 -> "------習慣王------"
        totalXp >= 150 -> "------継続マスター------"
        totalXp >= 100 -> "------習慣戦士------"
        totalXp >= 40 -> "------見習い冒険者------"
        else -> "------習慣初心者------"
    }
}

fun calculateLevel(xp: Int): Int {

    return when {
        xp >= 450 -> 7
        xp >= 350 -> 6
        xp >= 250 -> 5
        xp >= 150 -> 4
        xp >= 100 -> 3
        xp >= 40 -> 2
        else -> 1
    }
}

fun calculateHabitLevel(xp: Int): Int {
    return when {
        xp >= 1000 -> 12
        xp >= 800 -> 11
        xp >= 560 -> 10
        xp >= 490 -> 9
        xp >= 420 -> 8
        xp >= 350 -> 7
        xp >= 280 -> 6
        xp >= 210 -> 5
        xp >= 120 -> 4
        xp >= 70 -> 3
        xp >= 30 -> 2
        else -> 1
    }
}