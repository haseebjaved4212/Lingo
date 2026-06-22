package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun HeartBar(hearts: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(Color(0xFFFFF0F0), RoundedCornerShape(16.dp))
            .border(1.5.dp, Color(0xFFFFC5C5), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val isFull = index < hearts
            Icon(
                imageVector = if (isFull) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Heart $index",
                tint = if (isFull) DuoPink else Color.Gray.copy(alpha = 0.4f),
                modifier = Modifier
                    .size(24.dp)
                    .padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "progress")
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(18.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(DuoLightGray)
    ) {
        // Soft bottom highlight line inside track
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress)
                .clip(RoundedCornerShape(9.dp))
                .background(DuoGreen)
        ) {
            // An inner 3D reflection highlight in the progress fill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Color.White.copy(alpha = 0.28f))
            )
        }
    }
}

@Composable
fun LessonCard(
    title: String,
    description: String,
    isCompleted: Boolean,
    xpReward: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val bottomShadowHeight = 4.dp
    // Active / completed colors align with DuoGreen and Color(0xFF46A302) shadow, else slate gray
    val shadowColor = if (isCompleted) Color(0xFF43A047) else Color(0xFFE2E8F0)
    val containerColor = if (isCompleted) Color(0xFFE8F5E9) else Color.White
    val borderColor = if (isCompleted) DuoGreen else DuoLightGray
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(shape)
            .background(shadowColor)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = bottomShadowHeight)
                .background(containerColor, shape)
                .border(2.dp, borderColor, shape)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoDarkGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            if (isCompleted) DuoGreen else DuoBlue,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isCompleted) "✓ DONE" else "+$xpReward XP",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun DuoButton3D(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = DuoGreen,
    shadowColor: Color = Color(0xFF46A302),
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val bottomShadowHeight = 5.dp
    val shape = RoundedCornerShape(16.dp)
    
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (enabled) shadowColor else DuoLightGray.copy(alpha = 0.8f))
            .clickable(enabled = enabled) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (enabled) bottomShadowHeight else 1.dp)
                .background(if (enabled) containerColor else DuoLightGray, shape)
                .padding(vertical = 14.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

@Composable
fun DuoOptionCard3D(
    text: String,
    index: Int,
    isSelected: Boolean,
    isCheckable: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val bottomShadowHeight = 4.dp
    
    // Choose beautiful background colors for the badge element to enhance high visual interest (like Sky, Gold, Pink, Soft Teal)
    val badgeBgColor = when (index % 4) {
        0 -> Color(0xFFE0F2FE) // Sky
        1 -> Color(0xFFFEF3C7) // Amber
        2 -> Color(0xFFFCE7F3) // Pink
        else -> Color(0xFFD1FAE5) // Emerald
    }
    
    val shadowColor = if (isSelected) Color(0xFF46A302) else Color(0xFFE2E8F0)
    val containerColor = if (isSelected) Color(0xFFF1F8E9) else Color.White
    val borderColor = if (isSelected) DuoGreen else DuoLightGray
    
    Box(
        modifier = modifier
            .clip(shape)
            .background(shadowColor)
            .clickable(enabled = isCheckable) { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = bottomShadowHeight)
                .background(containerColor, shape)
                .border(2.dp, borderColor, shape)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBgColor),
                contentAlignment = Alignment.Center
            ) {
                val emoji = when (index % 4) {
                    0 -> "🥖"
                    1 -> "💧"
                    2 -> "🥛"
                    else -> "🍎"
                }
                Text(text = emoji, fontSize = 26.sp)
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoDarkGray
                )
                Text(
                    text = "Option ${index + 1}",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
