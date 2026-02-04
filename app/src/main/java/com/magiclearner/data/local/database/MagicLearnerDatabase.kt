package com.magiclearner.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.magiclearner.data.local.dao.*
import com.magiclearner.data.local.entities.*

@Database(
    entities = [
        User::class,
        KidProfile::class,
        Word::class,
        LearningProgress::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MagicLearnerDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun kidProfileDao(): KidProfileDao
    abstract fun wordDao(): WordDao
    abstract fun learningProgressDao(): LearningProgressDao

    companion object {
        @Volatile
        private var INSTANCE: MagicLearnerDatabase? = null

        fun getDatabase(context: Context): MagicLearnerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MagicLearnerDatabase::class.java,
                    "magic_learner_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
