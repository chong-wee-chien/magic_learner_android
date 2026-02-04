package com.magiclearner.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.magiclearner.MagicLearnerApplication
import com.magiclearner.data.local.entities.LearningProgress
import com.magiclearner.data.local.entities.Word
import kotlinx.coroutines.launch

class VocabularyViewModel : ViewModel() {

    private val database = MagicLearnerApplication.instance.database
    private val sharedPrefs = MagicLearnerApplication.instance.sharedPrefs

    private val _words = MutableLiveData<List<Word>>()
    val words: LiveData<List<Word>> = _words

    private val _currentPosition = MutableLiveData(0)
    val currentPosition: LiveData<Int> = _currentPosition

    private val _category = MutableLiveData<String>()
    val category: LiveData<String> = _category

    private val _sessionComplete = MutableLiveData(false)
    val sessionComplete: LiveData<Boolean> = _sessionComplete

    fun loadWords(category: String) {
        _category.value = category
        viewModelScope.launch {
            val wordList = database.wordDao().getWordsByCategorySync(category)
            _words.value = wordList
        }
    }

    fun onPageChanged(position: Int) {
        _currentPosition.value = position
    }

    fun getCurrentWord(): Word? {
        val position = _currentPosition.value ?: 0
        return _words.value?.getOrNull(position)
    }

    fun markAsKnown() {
        viewModelScope.launch {
            val activeProfile = database.kidProfileDao().getActiveProfile()
            val currentWord = getCurrentWord()
            
            if (activeProfile != null && currentWord != null) {
                val existing = database.learningProgressDao()
                    .getProgress(activeProfile.profileId, currentWord.wordId)
                
                if (existing != null) {
                    val updated = existing.copy(
                        isLearned = true,
                        masteryScore = 100,
                        timesPracticed = existing.timesPracticed + 1,
                        lastPracticedAt = System.currentTimeMillis()
                    )
                    database.learningProgressDao().updateProgress(updated)
                } else {
                    val progress = LearningProgress(
                        kidProfileId = activeProfile.profileId,
                        wordId = currentWord.wordId,
                        isLearned = true,
                        masteryScore = 100,
                        timesPracticed = 1,
                        lastPracticedAt = System.currentTimeMillis()
                    )
                    database.learningProgressDao().insertProgress(progress)
                }
            }
        }
    }

    fun markAsLearning() {
        viewModelScope.launch {
            val activeProfile = database.kidProfileDao().getActiveProfile()
            val currentWord = getCurrentWord()
            
            if (activeProfile != null && currentWord != null) {
                val existing = database.learningProgressDao()
                    .getProgress(activeProfile.profileId, currentWord.wordId)
                
                if (existing != null) {
                    val updated = existing.copy(
                        isLearned = false,
                        masteryScore = 50,
                        timesPracticed = existing.timesPracticed + 1,
                        lastPracticedAt = System.currentTimeMillis()
                    )
                    database.learningProgressDao().updateProgress(updated)
                } else {
                    val progress = LearningProgress(
                        kidProfileId = activeProfile.profileId,
                        wordId = currentWord.wordId,
                        isLearned = false,
                        masteryScore = 50,
                        timesPracticed = 1,
                        lastPracticedAt = System.currentTimeMillis()
                    )
                    database.learningProgressDao().insertProgress(progress)
                }
            }
        }
    }

    fun completeSession() {
        _sessionComplete.value = true
    }
}
