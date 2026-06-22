package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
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

    val currentQuestion = questions.getOrNull(currentIndex)
    val totalQuestions = questions.size

    // Selected multiple-choice index
    var selectedOption by remember { mutableStateOf<String?>(null) }
    // Typed text state
    var typedAnswer by remember { mutableStateOf("") }
    
    val keyboardController = LocalSoftwareKeyboardController.current

    // Session termination dialogues
    var showQuitDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showFailureDialog by remember { mutableStateOf(false) }
    var finalXpGained by remember { mutableStateOf(0) }

    // Reset local selection on question index change
    LaunchedEffect(currentIndex) {
        selectedOption = null
        typedAnswer = ""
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
                            contentDescription = "Quit Lesson",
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
                // --- Question Prompt Header ---
                Text(
                    text = "QUESTION ${currentIndex + 1} OF $totalQuestions",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoBlue,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = currentQuestion.question,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DuoDarkGray,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                if (currentQuestion.isOpenEnded) {
                    // --- Open Ended Typing Mode ---
                    OutlinedTextField(
                        value = typedAnswer,
                        onValueChange = { typedAnswer = it },
                        placeholder = { Text("Type your translation here...", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DuoGreen,
                            unfocusedBorderColor = DuoLightGray,
                            focusedContainerColor = DuoSurface,
                            unfocusedContainerColor = DuoSurface
                        )
                    )
                } else {
                    // --- Multiple Choice Options ---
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
                }

                Spacer(modifier = Modifier.weight(1f))

                // --- Action Button (Submit Answer) ---
                if (feedback == null) {
                    val isEnabled = if (currentQuestion.isOpenEnded) typedAnswer.isNotBlank() else selectedOption != null
                    DuoButton3D(
                        onClick = {
                            keyboardController?.hide()
                            if (currentQuestion.isOpenEnded) {
                                viewModel.submitTextAnswer(typedAnswer)
                            } else {
                                selectedOption?.let { viewModel.submitChoiceAnswer(it) }
                            }
                        },
                        enabled = isEnabled && !isLoading,
                        containerColor = DuoGreen,
                        shadowColor = Color(0xFF46A302),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                "CHECK TRANSLATION",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // --- Floating Feedback Bottom Banner ---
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
                                is MainViewModel.FeedbackState.Correct -> "Excellent! You are correct."
                                is MainViewModel.FeedbackState.Incorrect -> "Keep practices going!"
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
                                text = "Correct answer: ${fb.correctText}",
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
                                            onNavigateBack() // aborted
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
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // --- Quit Session Dialog ---
    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            title = { Text("Are you sure?", fontWeight = FontWeight.Bold) },
            text = { Text("You will lose all your progress in this active session.") },
            confirmButton = {
                TextButton(onClick = {
                    showQuitDialog = false
                    onNavigateBack()
                }) {
                    Text("QUIT", color = DuoPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitDialog = false }) {
                    Text("CONTINUE STUDY", color = DuoGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // --- Success Completion Dialog ---
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                Text(
                    "🎉 Session Finished!",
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
                        text = "Awesome work! You completed the learning module cleanly.",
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
                            text = "+$finalXpGained XP EARNED",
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
                    Text("AWESOME", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // --- Failure Dialog ---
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
                    "No Hearts Left",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    "You ran out of hearts doing this module, but don't worry! Try practicing more to lock down those translations.",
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
