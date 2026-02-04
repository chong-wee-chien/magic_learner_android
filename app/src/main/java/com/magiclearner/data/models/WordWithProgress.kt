package com.magiclearner.data.models

import com.magiclearner.data.local.entities.LearningProgress
import com.magiclearner.data.local.entities.Word

data class WordWithProgress(
    val word: Word,
    val progress: LearningProgress?
)
