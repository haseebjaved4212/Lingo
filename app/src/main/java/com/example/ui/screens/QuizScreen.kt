package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val questions by viewModel.questions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val hearts by viewModel.hearts.collectAsState()
    val xpEarned by viewModel.xpEarned.collectAsState()
    val feedback by viewModel.lastAnswerFeedback.collectAsState()
    val isLoading by viewModel.isLoadingQuiz.collectAsState()
    val quizError by viewModel.quizError.collectAsState()

    val currentQuestion = questions.getOrNull(currentIndex)
    val totalQuestions = questions.size

    var selectedOption by remember { mutableStateOf<String?>(null) }

    var showQuitDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showFailureDialog by remember { mutableStateOf(false) }
    var finalXpGained by remember { mutableStateOf(0) }

    LaunchedEffect(currentIndex) {
        selectedOption = null
    }

    if (isLoading && questions.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI Loading",
                    tint = DuoBlue,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "GEMINI IS GENERATING QUESTIONS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoBlue,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Crafting custom adaptive quizzes using gemini-3.5-flash. This takes a brief moment...",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DuoDarkGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
                Spacer(modifier = Modifier.height(32.dp))
                CircularProgressIndicator(color = DuoBlue)
            }
        }
        return
    }

    if (quizError != null && questions.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Error",
                    tint = DuoPink,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Oops, something went wrong!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoDarkGray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = quizError ?: "Unknown generation error.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { viewModel.startAiQuiz() },
                    colors = ButtonDefaults.buttonColors(containerColor = DuoBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("TRY AGAIN", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onNavigateBack) {
                    Text("GO BACK", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    if (currentQuestion == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = DuoGreen)
        }
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { showQuitDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Quiz",
                            tint = DuoDarkGray
                        )
                    }

                    ProgressBar(
                        progress = if (totalQuestions > 0) (currentIndex.toFloat() / totalQuestions.toFloat()) else 0f,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp)
                    )

                    HeartBar(hearts = hearts)
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Powered",
                        tint = DuoGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "GEMINI ACTIVE AI QUIZ - QUESTION ${currentIndex + 1} OF $totalQuestions",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DuoBlue,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = currentQuestion.question,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoDarkGray,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    currentQuestion.options.forEachIndexed { index, option ->
                        val isSelected = selectedOption == option
                        DuoOptionCard3D(
                            text = option,
                            index = index,
                            isSelected = isSelected,
                            isCheckable = feedback == null,
                            onClick = {
                                selectedOption = option
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (feedback == null) {
                    DuoButton3D(
                        onClick = {
                            selectedOption?.let { viewModel.submitChoiceAnswer(it) }
                        },
                        enabled = selectedOption != null,
                        containerColor = DuoGreen,
                        shadowColor = Color(0xFF46A302),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            "CHECK TRANSLATION",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = feedback != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                feedback?.let { fb ->
                    val bannerColor = when (fb) {
                        is MainViewModel.FeedbackState.Correct -> Color(0xFFE8F5E9)
                        is MainViewModel.FeedbackState.Incorrect -> Color(0xFFFFF0F0)
                    }
                    val textColor = when (fb) {
                        is MainViewModel.FeedbackState.Correct -> Color(0xFF2E7D32)
                        is MainViewModel.FeedbackState.Incorrect -> Color(0xFFC62828)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bannerColor)
                            .navigationBarsPadding()
                            .padding(24.dp)
                    ) {
                        Text(
                            text = when (fb) {
                                is MainViewModel.FeedbackState.Correct -> "Awesome! That's correct."
                                is MainViewModel.FeedbackState.Incorrect -> "Incorrect!"
                            },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = when (fb) {
                                is MainViewModel.FeedbackState.Correct -> fb.msg
                                is MainViewModel.FeedbackState.Incorrect -> fb.msg
                            },
                            fontSize = 14.sp,
                            color = textColor.copy(alpha = 0.8f)
                        )

                        if (fb is MainViewModel.FeedbackState.Incorrect) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Correct option was: ${fb.correctText}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        DuoButton3D(
                            onClick = {
                                viewModel.nextQuestion { xpGained, completed ->
                                    if (!completed) {
                                        if (hearts <= 0) {
                                            showFailureDialog = true
                                        } else {
                                            onNavigateBack()
                                        }
                                    } else {
                                        finalXpGained = xpGained
                                        showSuccessDialog = true
                                    }
                                }
                            },
                            containerColor = if (fb is MainViewModel.FeedbackState.Correct) DuoGreen else DuoPink,
                            shadowColor = if (fb is MainViewModel.FeedbackState.Correct) Color(0xFF43A047) else Color(0xFFC62828),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text(
                                text = "CONTINUE",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            title = { Text("Are you sure?", fontWeight = FontWeight.Bold) },
            text = { Text("You will lose all XP earned in this AI arena session if you quit.") },
            confirmButton = {
                TextButton(onClick = {
                    showQuitDialog = false
                    onNavigateBack()
                }) {
                    Text("CONFIRM QUIT", color = DuoPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitDialog = false }) {
                    Text("KEEP PRACTICING", color = DuoGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                Text(
                    "🏆 AI Quiz Conquered!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Outstanding! You cleared the custom AI-generated quiz seamlessly.",
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+$finalXpGained XP COMPLETED",
                            color = DuoGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DuoGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("RETURN HOME", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showFailureDialog) {
        AlertDialog(
            onDismissRequest = { },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Hearts Empty",
                    tint = DuoPink,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    "No Hearts Remaining",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    "The AI questions challenged you! Do some basic modules first to replenish your confidence and try again.",
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFailureDialog = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DuoPink),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("RETURN HOME", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
