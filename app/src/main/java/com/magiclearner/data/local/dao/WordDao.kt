package com.magiclearner.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.magiclearner.data.local.entities.Word

@Dao
interface WordDao {
    @Query("SELECT * FROM words WHERE category = :category ORDER BY wordText ASC")
    fun getWordsByCategory(category: String): LiveData<List<Word>>

    @Query("SELECT * FROM words WHERE category = :category ORDER BY wordText ASC")
    suspend fun getWordsByCategorySync(category: String): List<Word>

    @Query("SELECT * FROM words WHERE wordId = :wordId")
    suspend fun getWord(wordId: Long): Word?

    @Query("SELECT DISTINCT category FROM words ORDER BY category ASC")
    fun getAllCategories(): LiveData<List<String>>

    @Query("SELECT DISTINCT category FROM words ORDER BY category ASC")
    suspend fun getAllCategoriesSync(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: Word): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<Word>)

    @Update
    suspend fun updateWord(word: Word)

    @Delete
    suspend fun deleteWord(word: Word)

    @Query("DELETE FROM words")
    suspend fun deleteAllWords()
}
