package com.magiclearner.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.magiclearner.MagicLearnerApplication
import com.magiclearner.data.local.entities.KidProfile
import kotlinx.coroutines.launch

class KidsMainViewModel : ViewModel() {

    private val database = MagicLearnerApplication.instance.database

    private val _activeProfile = MutableLiveData<KidProfile?>()
    val activeProfile: LiveData<KidProfile?> = _activeProfile

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun loadActiveProfile() {
        viewModelScope.launch {
            try {
                val profile = database.kidProfileDao().getActiveProfile()
                _activeProfile.value = profile
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load profile: ${e.message}"
            }
        }
    }
}
