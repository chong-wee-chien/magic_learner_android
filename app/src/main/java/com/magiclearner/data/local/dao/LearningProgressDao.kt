package com.magiclearner.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.magiclearner.data.local.entities.LearningProgress
import com.magiclearner.data.models.WordWithProgress

@Dao
interface LearningProgressDao {
    @Query("SELECT * FROM learning_progress WHERE kidProfileId = :profileId AND wordId = :wordId")
    suspend fun getProgress(profileId: Long, wordId: Long): LearningProgress?

    @Query("SELECT * FROM learning_progress WHERE kidProfileId = :profileId")
    fun getProfileProgress(profileId: Long): LiveData<List<LearningProgress>>

    @Query("SELECT * FROM learning_progress WHERE kidProfileId = :profileId AND isLearned = 1")
    suspend fun getLearnedWords(profileId: Long): List<LearningProgress>

    @Query("SELECT COUNT(*) FROM learning_progress WHERE kidProfileId = :profileId AND isLearned = 1 AND lastPracticedAt >= :weekAgo")
    suspend fun getWordsLearnedThisWeek(profileId: Long, weekAgo: Long): Int

    @Query("""
        SELECT AVG(masteryScore) as avgScore
        FROM learning_progress
        INNER JOIN words ON learning_progress.wordId = words.wordId
        WHERE learning_progress.kidProfileId = :profileId AND words.category = :category
    """)
    suspend fun getAverageMasteryByCategory(profileId: Long, category: String): Float?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: LearningProgress): Long

    @Update
    suspend fun updateProgress(progress: LearningProgress)

    @Delete
    suspend fun deleteProgress(progress: LearningProgress)

    @Query("DELETE FROM learning_progress WHERE kidProfileId = :profileId")
    suspend fun deleteAllProgressForProfile(profileId: Long)
}
