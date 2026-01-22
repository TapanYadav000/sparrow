package com.opensociety.sparrow

import android.app.Application
import android.util.Log
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.storage.AppDatabase
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApplication : Application() {

    companion object {
        lateinit var database: AppDatabase
            private set
    }

    override fun onCreate() {
        super.onCreate()
        // Log the application creation process
        Log.d("MyApplication", "onCreate called")
        try {
            // Initialize TokenManager instead of RetrofitInstance
            Log.d("MyApplication", "Initializing TokenManager")
            TokenManager.init(this)

            // Enable Firebase messaging auto-init
            Log.d("MyApplication", "Initializing Firebase Messaging")
            FirebaseMessaging.getInstance().isAutoInitEnabled = true

            // Initialize the Room database (this line should be removed or replaced by `getDatabase`)
            // Log database initialization
            Log.d("MyApplication", "Initializing Room database")
            database = AppDatabase.getDatabase(this)

            // Log after database initialization
            Log.d("MyApplication", "Database initialized successfully")

            // Set the default uncaught exception handler to log uncaught exceptions
            Log.d("MyApplication", "Setting uncaught exception handler")
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                Log.wtf("UncaughtException", "Unexpected exception in thread: ${thread.name}", throwable)
            }
        } catch (e: Exception) {
            Log.e("MyApplication", "Error during application initialization", e)
        }
    }
}
        // Initialize the Room database (this line should be removed or replaced by `getDatabase`)
        // database = Room.databaseBuilder(
        //     applicationContext,
        //     AppDatabase::class.java, "app_database"
        // )
        //     .addMigrations(DatabaseMigrations.MIGRATION_1_2) // Add migrations here
        //     .build()

        // Reset (delete) the database to ensure fresh creation
//        AppDatabase.resetDatabase(this)
        // Initialize the Room database using `AppDatabase.getDatabase`
      /*  database = AppDatabase.getDatabase(this)

        // Set the default uncaught exception handler to log uncaught exceptions
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.wtf("UncaughtException", "Unexpected exception in thread: ${thread.name}", throwable)
        }
    }
}*/


