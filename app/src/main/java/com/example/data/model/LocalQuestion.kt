package com.example.data.model

data class LocalQuestion(
    val id: String,
    val question: String,
    val correct: String,
    val options: List<String>,
    val isOpenEnded: Boolean = false
)
