package com.magiclearner.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class Word(
    @PrimaryKey(autoGenerate = true)
    val wordId: Long = 0,
    val wordText: String, // e.g., "Lion"
    val category: String, // "Animals", "Colors", "Action Verbs", etc.
    val imageUrl: String?, // URL or local resource path
    val audioUrl: String?, // pronunciation audio
    val difficultyLevel: Int = 1, // 1-5
    val translations: String? // JSON: {"zh-cn":"狮子","zh-hk":"獅子","ms":"Singa","th":"สิงโต"}
)
