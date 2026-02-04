package com.magiclearner.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.magiclearner.MagicLearnerApplication
import com.magiclearner.data.local.entities.User
import kotlinx.coroutines.launch
import java.util.UUID

class LoginViewModel : ViewModel() {

    private val database = MagicLearnerApplication.instance.database
    private val sharedPrefs = MagicLearnerApplication.instance.sharedPrefs

    private val _authState = MutableLiveData<AuthState>(AuthState.Idle)
    val authState: LiveData<AuthState> = _authState

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val user: User) : AuthState()
        data class Error(val message: String) : AuthState()
    }

    fun handleGoogleSignIn(userId: String, name: String, email: String, photoUrl: String?) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val roomId = generateRoomId()
                val user = User(
                    userId = userId,
                    name = name,
                    email = email,
                    profilePhotoUrl = photoUrl,
                    roomId = roomId,
                    authProvider = "google"
                )
                
                database.userDao().insertUser(user)
                sharedPrefs.currentUserId = userId
                _authState.value =AuthState.Success(user)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun handleAppleSignIn(userId: String, name: String, email: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val roomId = generateRoomId()
                val user = User(
                    userId = userId,
                    name = name,
                    email = email,
                    profilePhotoUrl = null,
                    roomId = roomId,
                    authProvider = "apple"
                )
                
                database.userDao().insertUser(user)
                sharedPrefs.currentUserId = userId
                _authState.value = AuthState.Success(user)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun handleCodeLogin(code: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                // TODO: Implement code-based authentication
                // For now, create a temporary user
                val userId = "code_$code"
                val roomId = generateRoomId()
                val user = User(
                    userId = userId,
                    name = "Parent User",
                    email = "parent@example.com",
                    profilePhotoUrl = null,
                    roomId = roomId,
                    authProvider = "code"
                )
                
                database.userDao().insertUser(user)
                sharedPrefs.currentUserId = userId
                _authState.value = AuthState.Success(user)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    private fun generateRoomId(): String {
        // Generate a random 8-character room ID (e.g., "xg7t&T5q")
        val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789&"
        return (1..8)
            .map { chars.random() }
            .joinToString("")
    }

    fun checkExistingSession() {
        viewModelScope.launch {
            val userId = sharedPrefs.currentUserId
            if (userId != null) {
                val user = database.userDao().getUser(userId)
                if (user != null) {
                    _authState.value = AuthState.Success(user)
                }
            }
        }
    }
}
