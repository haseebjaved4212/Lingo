package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val id: Int = 1,
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val lastActiveTimestamp: Long = 0L,
    val completedLessonsCsv: String = "",
    val selectedLanguage: String = "Spanish"
) {
    fun isLessonCompleted(lessonId: String): Boolean {
        return completedLessonsCsv.split(",").contains(lessonId)
    }

    fun completeLesson(lessonId: String): UserProgress {
        if (isLessonCompleted(lessonId)) return this
        val newCsv = if (completedLessonsCsv.isEmpty()) lessonId else "$completedLessonsCsv,$lessonId"
        return this.copy(completedLessonsCsv = newCsv)
    }
}
