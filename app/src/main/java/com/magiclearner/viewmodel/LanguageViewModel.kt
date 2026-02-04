package com.magiclearner.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.magiclearner.MagicLearnerApplication
import kotlinx.coroutines.launch

class LanguageViewModel : ViewModel() {

    private val database = MagicLearnerApplication.instance.database
    private val sharedPrefs = MagicLearnerApplication.instance.sharedPrefs

    private val _currentLanguage = MutableLiveData<String>()
    val currentLanguage: LiveData<String> = _currentLanguage

    fun loadCurrentLanguage() {
        viewModelScope.launch {
            // Try to get from active profile first
            val activeProfile = database.kidProfileDao().getActiveProfile()
            val language = activeProfile?.selectedLanguage ?: sharedPrefs.selectedLanguage
            _currentLanguage.value = language
        }
    }

    fun saveLanguageSelection(languageCode: String) {
        viewModelScope.launch {
            // Save to active profile if exists
            val activeProfile = database.kidProfileDao().getActiveProfile()
            activeProfile?.let {
                val updated = it.copy(selectedLanguage = languageCode)
                database.kidProfileDao().updateProfile(updated)
            }
            
            // Also save to shared prefs as default
            sharedPrefs.selectedLanguage = languageCode
        }
    }
}
