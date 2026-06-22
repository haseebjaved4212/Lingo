package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val userProgress by viewModel.userProgress.collectAsState()

    val completedCount = listOf("basics", "greetings", "numbers")
        .count { userProgress.isLessonCompleted(it) }

    val languages = listOf(
        LanguageItem("Spanish", "🇪🇸"),
        LanguageItem("French", "🇫🇷"),
        LanguageItem("German", "🇩🇪"),
        LanguageItem("Italian", "🇮🇹")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = PaddingValues(16.dp)
    ) {
        // --- Avatar & User Info ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(DuoGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "LL",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Ambitious Polyglot",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoDarkGray
                )
                Text(
                    text = "Level 1 Scholar",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // --- Core Stats Highlights ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Streak Card
                StatCard(
                    icon = Icons.Default.Whatshot,
                    iconColor = DuoOrange,
                    label = "Active Streak",
                    value = "${userProgress.streakDays} days",
                    modifier = Modifier.weight(1f)
                )

                // XP Card
                StatCard(
                    icon = Icons.Default.Star,
                    iconColor = DuoGold,
                    label = "Total Points",
                    value = "${userProgress.totalXp} XP",
                    modifier = Modifier.weight(1f)
                )

                // Lessons Card
                StatCard(
                    icon = Icons.Default.CheckCircle,
                    iconColor = DuoGreen,
                    label = "Finished",
                    value = "$completedCount / 3",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // --- Language Selector Section ---
        item {
            Text(
                text = "My Study Language",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DuoDarkGray,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                languages.forEach { lang ->
                    val isSelected = lang.name == userProgress.selectedLanguage
                    val shadowColor = if (isSelected) Color(0xFF43A047) else Color(0xFFE2E8F0)
                    val containerColor = if (isSelected) Color(0xFFF1F8E9) else Color.White
                    val borderColor = if (isSelected) DuoGreen else DuoLightGray

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(shadowColor)
                            .clickable { viewModel.changeLanguage(lang.name) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                                .background(containerColor, RoundedCornerShape(16.dp))
                                .border(2.dp, borderColor, RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = lang.flag,
                                    fontSize = 24.sp,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Text(
                                    text = lang.name,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DuoDarkGray
                                )
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Done,
                                    contentDescription = "Selected",
                                    tint = DuoGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Milestone Achievements Section ---
        item {
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "Milestones unlocked",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DuoDarkGray,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AchievementRow(
                    icon = Icons.Default.WorkspacePremium,
                    iconColor = DuoGold,
                    title = "Bronze Scholar",
                    desc = "Clear at least 1 lesson module.",
                    progress = if (completedCount >= 1) 1f else 0f,
                    progressText = "$completedCount/1"
                )

                AchievementRow(
                    icon = Icons.Default.MilitaryTech,
                    iconColor = DuoOrange,
                    title = "Dedicated Scholar",
                    desc = "Clear all 3 lesson modules.",
                    progress = if (completedCount == 3) 1f else completedCount / 3f,
                    progressText = "$completedCount/3"
                )

                AchievementRow(
                    icon = Icons.Default.Whatshot,
                    iconColor = DuoPink,
                    title = "Double Streak Master",
                    desc = "Preserve a continuous 2 days streak.",
                    progress = if (userProgress.streakDays >= 2) 1f else userProgress.streakDays / 2f,
                    progressText = "${userProgress.streakDays}/2"
                )
            }
        }
    }
}

@Composable
fun StatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(108.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DuoSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DuoLightGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DuoDarkGray
            )
            Text(
                text = label,
                fontSize = 10.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun AchievementRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    title: String,
    desc: String,
    progress: Float,
    progressText: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DuoLightGray, RoundedCornerShape(16.dp))
            .background(DuoSurface, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DuoDarkGray
            )
            Text(
                text = desc,
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = DuoGreen,
                trackColor = DuoLightGray
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = progressText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = DuoDarkGray
        )
    }
}

data class LanguageItem(val name: String, val flag: String)
