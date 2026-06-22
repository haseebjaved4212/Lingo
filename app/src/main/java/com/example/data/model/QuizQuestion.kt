package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class QuizQuestion(
    val question: String,
    val correct: String,
    val options: List<String>
)

@JsonClass(generateAdapter = true)
data class QuizResponse(
    val questions: List<QuizQuestion>
)
