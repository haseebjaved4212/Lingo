package com.example.data.repository

import com.example.data.database.UserProgress
import com.example.data.database.UserProgressDao
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class UserRepository(private val userProgressDao: UserProgressDao) {

    val userProgress: Flow<UserProgress?> = userProgressDao.getUserProgress()

    suspend fun getProgressOnce(): UserProgress {
        return userProgressDao.getUserProgressOnce() ?: UserProgress()
    }

    suspend fun selectLanguage(language: String) {
        val current = getProgressOnce()
        userProgressDao.saveUserProgress(current.copy(selectedLanguage = language))
    }

    suspend fun completeLesson(lessonId: String, xpEarned: Int) {
        val currentProgress = getProgressOnce()
        
        val newXp = currentProgress.totalXp + xpEarned
        val lastActive = currentProgress.lastActiveTimestamp
        val currentTimestamp = System.currentTimeMillis()
        val newStreak = calculateStreak(lastActive, currentTimestamp, currentProgress.streakDays)
        
        val baseProgress = currentProgress.completeLesson(lessonId)
        val updatedProgress = baseProgress.copy(
            totalXp = newXp,
            streakDays = newStreak,
            lastActiveTimestamp = currentTimestamp
        )
        
        userProgressDao.saveUserProgress(updatedProgress)
    }

    private fun calculateStreak(lastActive: Long, current: Long, currentStreak: Int): Int {
        if (lastActive == 0L) {
            return 1
        }
        
        val lastCal = Calendar.getInstance().apply { timeInMillis = lastActive }
        val currCal = Calendar.getInstance().apply { timeInMillis = current }
        
        val lastDayOfYear = lastCal.get(Calendar.DAY_OF_YEAR)
        val lastYear = lastCal.get(Calendar.YEAR)
        
        val currDayOfYear = currCal.get(Calendar.DAY_OF_YEAR)
        val currYear = currCal.get(Calendar.YEAR)
        
        return if (currYear == lastYear) {
            when (currDayOfYear - lastDayOfYear) {
                0 -> if (currentStreak == 0) 1 else currentStreak
                1 -> currentStreak + 1
                else -> 1
            }
        } else {
            if (lastCal.get(Calendar.MONTH) == Calendar.DECEMBER && 
                currCal.get(Calendar.MONTH) == Calendar.JANUARY && 
                currCal.get(Calendar.DAY_OF_MONTH) == 1 &&
                lastCal.get(Calendar.DAY_OF_MONTH) == 31) {
                currentStreak + 1
            } else {
                1
            }
        }
    }
}
