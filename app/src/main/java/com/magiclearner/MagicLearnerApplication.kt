package com.magiclearner

import android.app.Application
import com.magiclearner.data.local.database.MagicLearnerDatabase
import com.magiclearner.utils.SampleDataSeeder
import com.magiclearner.utils.SharedPreferencesManager

class MagicLearnerApplication : Application() {
    
    val database: MagicLearnerDatabase by lazy {
        MagicLearnerDatabase.getDatabase(this)
    }

    val sharedPrefs: SharedPreferencesManager by lazy {
        SharedPreferencesManager(this)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // Seed sample data
        SampleDataSeeder(database).seedDatabase()
    }

    companion object {
        lateinit var instance: MagicLearnerApplication
            private set
    }
}
