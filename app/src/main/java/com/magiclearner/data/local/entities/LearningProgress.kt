package com.magiclearner.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "learning_progress",
    foreignKeys = [
        ForeignKey(
            entity = KidProfile::class,
            parentColumns = ["profileId"],
            childColumns = ["kidProfileId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Word::class,
            parentColumns = ["wordId"],
            childColumns = ["wordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("kidProfileId"), Index("wordId")]
)
data class LearningProgress(
    @PrimaryKey(autoGenerate = true)
    val progressId: Long = 0,
    val kidProfileId: Long,
    val wordId: Long,
    val isLearned: Boolean = false,
    val timesPracticed: Int = 0,
    val masteryScore: Int = 0, // 0-100
    val lastPracticedAt: Long? = null,
    val firstSeenAt: Long = System.currentTimeMillis()
)
