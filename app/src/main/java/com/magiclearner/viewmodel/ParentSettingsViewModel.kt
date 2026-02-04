package com.magiclearner.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.magiclearner.MagicLearnerApplication
import com.magiclearner.data.local.entities.KidProfile
import com.magiclearner.data.local.entities.User
import kotlinx.coroutines.launch
import java.util.Calendar

class ParentSettingsViewModel : ViewModel() {

    private val database = MagicLearnerApplication.instance.database
    private val sharedPrefs = MagicLearnerApplication.instance.sharedPrefs

    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser

    private val _kidProfiles = MutableLiveData<List<KidProfile>>()
    val kidProfiles: LiveData<List<KidProfile>> = _kidProfiles

    private val _progressStats = MutableLiveData<ProgressStats>()
    val progressStats: LiveData<ProgressStats> = _progressStats

    private val _selectedLanguage = MutableLiveData<String>()
    val selectedLanguage: LiveData<String> = _selectedLanguage

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    data class ProgressStats(
        val newWordsThisWeek: Int,
        val growthPercent: Int,
        val message: String,
        val categoryStats: Map<String, Int>
    )

    fun loadUserData() {
        viewModelScope.launch {
            try {
                val userId = sharedPrefs.currentUserId
                userId?.let {
                    val user = database.userDao().getUser(it)
                    _currentUser.value = user
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load user data: ${e.message}"
            }
        }
    }

    fun loadKidProfiles() {
        viewModelScope.launch {
            try {
                val userId = sharedPrefs.currentUserId
                userId?.let {
                    val profiles = database.kidProfileDao().getProfilesByParentSync(it)
                    _kidProfiles.value = profiles
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load profiles: ${e.message}"
            }
        }
    }

    fun loadProgressData() {
        viewModelScope.launch {
            try {
                val activeProfile = database.kidProfileDao().getActiveProfile()
                activeProfile?.let { profile ->
                    _selectedLanguage.value = profile.selectedLanguage
                    
                    // Calculate stats for this week
                    val calendar = Calendar.getInstance()
                    calendar.add(Calendar.DAY_OF_YEAR, -7)
                    val weekAgo = calendar.timeInMillis
                    
                    val wordsThisWeek = database.learningProgressDao()
                        .getWordsLearnedThisWeek(profile.profileId, weekAgo)
                    
                    // Get category progress
                    val categories = database.wordDao().getAllCategoriesSync()
                    val categoryStats = mutableMapOf<String, Int>()
                    
                    categories.take(3).forEach { category ->
                        val avgMastery = database.learningProgressDao()
                            .getAverageMasteryByCategory(profile.profileId, category) ?: 0f
                        categoryStats[category] = avgMastery.toInt()
                    }
                    
                    val stats = ProgressStats(
                        newWordsThisWeek = wordsThisWeek,
                        growthPercent = 12, // TODO: Calculate actual growth
                        message = "Great job! ${profile.name} is doing amazing!",
                        categoryStats = categoryStats
                    )
                    
                    _progressStats.value = stats
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load progress: ${e.message}"
            }
        }
    }

    fun selectProfile(profileId: Long) {
        viewModelScope.launch {
            try {
                database.kidProfileDao().setActiveProfile(profileId)
                sharedPrefs.activeProfileId = profileId
            } catch (e: Exception) {
                _errorMessage.value = "Failed to select profile: ${e.message}"
            }
        }
    }

    fun getProfileCount(callback: (Int) -> Unit) {
        viewModelScope.launch {
            try {
                val userId = sharedPrefs.currentUserId
                userId?.let {
                    val count = database.kidProfileDao().getProfileCount(it)
                    callback(count)
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to get profile count: ${e.message}"
            }
        }
    }
}
