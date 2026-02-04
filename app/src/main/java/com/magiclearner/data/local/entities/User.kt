package com.magiclearner.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val userId: String, // Google/Apple auth ID
    val name: String,
    val email: String,
    val profilePhotoUrl: String?,
    val roomId: String, // For family sharing
    val authProvider: String, // "google", "apple", "code"
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long = System.currentTimeMillis()
)
