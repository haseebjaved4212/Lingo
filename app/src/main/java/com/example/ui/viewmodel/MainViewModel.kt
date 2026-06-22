package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.UserProgress
import com.example.data.repository.UserRepository
import com.example.data.api.DuolingoAiService
import com.example.data.api.AiGradeResult
import com.example.data.model.LocalQuestion
import com.example.data.model.LessonDataProvider
import com.example.data.model.QuizQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = UserRepository(db.userProgressDao())
    private val aiService = DuolingoAiService()

    val userProgress: StateFlow<UserProgress> = repository.userProgress
        .map { it ?: UserProgress() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProgress()
        )

    private val _currentLessonId = MutableStateFlow<String?>(null)
    val currentLessonId = _currentLessonId.asStateFlow()

    private val _isAiQuiz = MutableStateFlow(false)
    val isAiQuiz = _isAiQuiz.asStateFlow()

    private val _questions = MutableStateFlow<List<LocalQuestion>>(emptyList())
    val questions = _questions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex = _currentQuestionIndex.asStateFlow()

    private val _hearts = MutableStateFlow(3)
    val hearts = _hearts.asStateFlow()

    private val _xpEarned = MutableStateFlow(0)
    val xpEarned = _xpEarned.asStateFlow()

    private val _isLoadingQuiz = MutableStateFlow(false)
    val isLoadingQuiz = _isLoadingQuiz.asStateFlow()

    private val _quizError = MutableStateFlow<String?>(null)
    val quizError = _quizError.asStateFlow()

    private val _lastAnswerFeedback = MutableStateFlow<FeedbackState?>(null)
    val lastAnswerFeedback = _lastAnswerFeedback.asStateFlow()

    sealed interface FeedbackState {
        data class Correct(val msg: String) : FeedbackState
        data class Incorrect(val msg: String, val correctText: String) : FeedbackState
    }

    fun changeLanguage(language: String) {
        viewModelScope.launch {
            repository.selectLanguage(language)
        }
    }

    fun startLocalLesson(lessonId: String) {
        val currentLang = userProgress.value.selectedLanguage
        val rawQuestions = LessonDataProvider.getQuestionsForLesson(lessonId, currentLang)
        _currentLessonId.value = lessonId
        _isAiQuiz.value = false
        _questions.value = rawQuestions
        _currentQuestionIndex.value = 0
        _hearts.value = 3
        _xpEarned.value = 0
        _lastAnswerFeedback.value = null
        _quizError.value = null
    }

    fun startAiQuiz() {
        val currentLang = userProgress.value.selectedLanguage
        _currentLessonId.value = "ai_quiz"
        _isAiQuiz.value = true
        _questions.value = emptyList()
        _currentQuestionIndex.value = 0
        _hearts.value = 3
        _xpEarned.value = 0
        _lastAnswerFeedback.value = null
        _quizError.value = null
        _isLoadingQuiz.value = true

        viewModelScope.launch {
            try {
                val geminiQuestions = aiService.generateQuizQuestions(currentLang)
                if (geminiQuestions.isNotEmpty()) {
                    _questions.value = geminiQuestions.mapIndexed { index, quiz ->
                        LocalQuestion(
                            id = "ai_$index",
                            question = quiz.question,
                            correct = quiz.correct,
                            options = quiz.options,
                            isOpenEnded = false
                        )
                    }
                    _quizError.value = null
                } else {
                    _quizError.value = "Failed to generate dynamic quiz. Please ensure your internet connection works and try again."
                }
            } catch (e: Exception) {
                _quizError.value = "Error generating AI Quiz: ${e.localizedMessage}"
            } finally {
                _isLoadingQuiz.value = false
            }
        }
    }

    fun submitChoiceAnswer(selectedAnswer: String) {
        val currentQ = _questions.value.getOrNull(_currentQuestionIndex.value) ?: return

        if (selectedAnswer.trim().equals(currentQ.correct.trim(), ignoreCase = true)) {
            _xpEarned.value += 10
            _lastAnswerFeedback.value = FeedbackState.Correct("Outstanding job! +10 XP")
        } else {
            val newHearts = _hearts.value - 1
            _hearts.value = newHearts.coerceAtLeast(0)
            _lastAnswerFeedback.value = FeedbackState.Incorrect(
                msg = "Let's learn from this mistake!",
                correctText = currentQ.correct
            )
        }
    }

    fun submitTextAnswer(typedAnswer: String) {
        val currentQ = _questions.value.getOrNull(_currentQuestionIndex.value) ?: return
        val currentLang = userProgress.value.selectedLanguage

        _isLoadingQuiz.value = true
        viewModelScope.launch {
            try {
                val grade = aiService.checkOpenEndedAnswer(
                    language = currentLang,
                    prompt = currentQ.question,
                    correctAnswer = currentQ.correct,
                    userAnswer = typedAnswer
                )
                if (grade.isCorrect) {
                    _xpEarned.value += 10
                    _lastAnswerFeedback.value = FeedbackState.Correct(grade.feedback + " +10 XP")
                } else {
                    val newHearts = _hearts.value - 1
                    _hearts.value = newHearts.coerceAtLeast(0)
                    _lastAnswerFeedback.value = FeedbackState.Incorrect(
                        msg = grade.feedback,
                        correctText = currentQ.correct
                    )
                }
            } catch (e: Exception) {
                val isCorrect = typedAnswer.trim().equals(currentQ.correct.trim(), ignoreCase = true)
                if (isCorrect) {
                    _xpEarned.value += 10
                    _lastAnswerFeedback.value = FeedbackState.Correct("Correct! Amazing work! +10 XP")
                } else {
                    val newHearts = _hearts.value - 1
                    _hearts.value = newHearts.coerceAtLeast(0)
                    _lastAnswerFeedback.value = FeedbackState.Incorrect(
                        msg = "Incorrect answer.",
                        correctText = currentQ.correct
                    )
                }
            } finally {
                _isLoadingQuiz.value = false
            }
        }
    }

    fun nextQuestion(onSessionFinished: (xpGained: Int, completed: Boolean) -> Unit) {
        _lastAnswerFeedback.value = null
        val nextIndex = _currentQuestionIndex.value + 1

        if (_hearts.value <= 0) {
            onSessionFinished(0, false)
            return
        }

        if (nextIndex >= _questions.value.size) {
            val finalXp = _xpEarned.value
            val lessonKey = _currentLessonId.value ?: "unknown"
            viewModelScope.launch {
                repository.completeLesson(lessonKey, finalXp)
                onSessionFinished(finalXp, true)
            }
        } else {
            _currentQuestionIndex.value = nextIndex
        }
    }
}
