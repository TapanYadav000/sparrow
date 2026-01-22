package com.opensociety.sparrow.storage

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.opensociety.sparrow.storage.inbox.Chat
import com.opensociety.sparrow.storage.inbox.ChatDao
import com.opensociety.sparrow.storage.inbox.Message
import com.opensociety.sparrow.storage.inbox.MessageDao

@Database(
    entities = [
//        ProfileEntity::class,
        Chat::class,
        Message::class,
        ChatMessageEntity::class,
        NotificationEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class) // Use the converters for list fields
abstract class AppDatabase : RoomDatabase() {
//    abstract fun profileDao(): ProfileDao
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Log.d("AppDatabase", "Initializing database...")

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database" // Database name
                )
//                    .fallbackToDestructiveMigration() // Use this if you want to clear the DB on schema change
                    .addMigrations(MIGRATION_1_2) // Use migration instead of destructive migration
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING) // Enable WAL for better performance
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            Log.d("AppDatabase", "Database created at version: ${db.version}")
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            Log.d("AppDatabase", "Database opened with version: ${db.version}")
                        }
                    })
                    .build()

                INSTANCE = instance
                instance
            }
        }

        // Migration strategy to handle schema change from version 1 to 2
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                Log.d("Migration", "Migrating from version 1 to 2")
                // Add new columns to the existing table
                database.execSQL("ALTER TABLE chat_messages ADD COLUMN timestamp INTEGER DEFAULT 0")
                Log.d("Migration", "Added column: timestamp")
                database.execSQL("ALTER TABLE chat_messages ADD COLUMN reply TEXT")
                Log.d("Migration", "Added column: reply")
                database.execSQL("ALTER TABLE chat_messages ADD COLUMN messageType TEXT DEFAULT 'text'")
                Log.d("Migration", "Added column: messageType")
                database.execSQL("ALTER TABLE chat_messages ADD COLUMN chatId TEXT NOT NULL")
                Log.d("Migration", "Added column: chatId")
                database.execSQL("ALTER TABLE chat_messages ADD COLUMN attachments TEXT")
                Log.d("Migration", "Added column: attachments")
                database.execSQL("ALTER TABLE chat_messages ADD COLUMN members TEXT")
                Log.d("Migration", "Added column: members")

                Log.d("Migration", "Migration complete")
            }
        }
    }

    // Optional: Function to reset (delete) the database
    fun resetDatabase(context: Context) {
        Log.d("AppDatabase", "Resetting database...")
        context.deleteDatabase("app_database")
        Log.d("AppDatabase", "Database deleted.")
    }
}



