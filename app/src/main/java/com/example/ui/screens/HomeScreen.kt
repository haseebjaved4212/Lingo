package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onStartLesson: (String) -> Unit,
    onStartQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userProgress by viewModel.userProgress.collectAsState()

    val flagEmoji = when (userProgress.selectedLanguage) {
        "Spanish" -> "🇪🇸"
        "French" -> "🇫🇷"
        "German" -> "🇩🇪"
        "Italian" -> "🇮🇹"
        else -> "🇪🇸"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = PaddingValues(16.dp)
    ) {
        // --- High Fidelity Header Section ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hello Learner!",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Keep up the momentum!",
                        fontSize = 22.sp,
                        color = DuoDarkGray,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Selected Language Badge
                Row(
                    modifier = Modifier
                        .background(DuoSurface, RoundedCornerShape(16.dp))
                        .border(1.dp, DuoLightGray, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = flagEmoji,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = userProgress.selectedLanguage,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DuoDarkGray
                    )
                }
            }
        }

        // --- Stats Dashboard (Streaks & XP Bar) ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Streak Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7EB)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DuoOrange.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DuoOrange.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Whatshot,
                                contentDescription = "Streak Flame",
                                tint = DuoOrange,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${userProgress.streakDays} Days",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = DuoOrange
                            )
                            Text(
                                text = "Daily Streak",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // XP Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF9FF)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DuoBlue.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DuoBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Total XP",
                                tint = DuoBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${userProgress.totalXp} XP",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = DuoBlue
                            )
                            Text(
                                text = "Points Earned",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // --- Custom AI Quiz Promotional Arena Card ---
        item {
            Spacer(modifier = Modifier.height(12.dp))
            val shape = RoundedCornerShape(20.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Color(0xFF005AC2)) // Darker blue base for 3D shadow depth
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp) // Expose 3D shadow depth
                        .background(
                            Brush.linearGradient(
                                listOf(DuoBlue, Color(0xFF0079FF))
                            ),
                            shape
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Powered",
                                tint = DuoGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "GEMINI AI QUIZ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = DuoGold,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Dynamic Artificial Intelligence Quiz",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Generate custom adaptive questions in ${userProgress.selectedLanguage} dynamically utilizing Gemini-3.5-flash.",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        DuoButton3D(
                            onClick = onStartQuiz,
                            containerColor = DuoGold,
                            shadowColor = Color(0xFFC09200), // Nice dark gold shadow for 3D effect
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "LAUNCH AI QUIZ ARENA",
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // --- Lesson Path Modules Header ---
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Your Learning Pathway",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DuoDarkGray,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        // --- Lesson cards ---
        item {
            LessonCard(
                title = "1. Basics Mode",
                description = "Learn primary phrases, apples, boys, girls and basic nouns.",
                isCompleted = userProgress.isLessonCompleted("basics"),
                xpReward = 50,
                onClick = { onStartLesson("basics") }
            )
        }

        item {
            LessonCard(
                title = "2. Greetings & Courtesy",
                description = "Express hello, good mornings, thanks, and basic greetings.",
                isCompleted = userProgress.isLessonCompleted("greetings"),
                xpReward = 50,
                onClick = { onStartLesson("greetings") }
            )
        }

        item {
            LessonCard(
                title = "3. Number Counting",
                description = "Identify digits 1 to 5 and simple mathematical structures.",
                isCompleted = userProgress.isLessonCompleted("numbers"),
                xpReward = 50,
                onClick = { onStartLesson("numbers") }
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
