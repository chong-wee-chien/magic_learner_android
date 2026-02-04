package com.magiclearner.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "kid_profiles",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["userId"],
            childColumns = ["parentUserId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("parentUserId")]
)
data class KidProfile(
    @PrimaryKey(autoGenerate = true)
    val profileId: Long = 0,
    val parentUserId: String,
    val name: String,
    val age: Int, // 3-8 years
    val profilePhotoUri: String?,
    val securityCode: String, // 4-digit PIN
    val selectedLanguage: String, // "en", "zh-cn", "zh-hk", "ms", "th"
    val isActive: Boolean = false, // Currently selected profile
    val createdAt: Long = System.currentTimeMillis()
)
