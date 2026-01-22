package com.opensociety.sparrow.storage.inbox

import android.util.Log
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class DatabaseMigrations {
    companion object {
        // Migration from version 1 to version 2
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                Log.d("DatabaseMigration", "Starting migration from 1 to 2")
                // Create the `chats` table
                try {
                    database.execSQL(
                        "CREATE TABLE IF NOT EXISTS `chats` (" +
                                "`id` TEXT NOT NULL, " +
                                "`name` TEXT NOT NULL, " +
                                "`lastMessage` TEXT, " +
                                "`lastMessageTimestamp` INTEGER NOT NULL, " +
                                "PRIMARY KEY(`id`))"
                    )

                    // Create the `messages` table
                    database.execSQL(
                        "CREATE TABLE IF NOT EXISTS `messages` (" +
                                "`id` TEXT NOT NULL, " +
                                "`chatId` TEXT NOT NULL, " +
                                "`content` TEXT NOT NULL, " +
                                "`timestamp` INTEGER NOT NULL, " +
                                "PRIMARY KEY(`id`), " +
                                "FOREIGN KEY(`chatId`) REFERENCES `chats`(`id`) ON DELETE CASCADE)"
                    )
                    // Create the `profile` table
                    database.execSQL(
                        "CREATE TABLE IF NOT EXISTS `profile` (" +
                                "`id` TEXT NOT NULL, " +
                                "`name` TEXT NOT NULL, " +
                                "`bio` TEXT NOT NULL, " +
                                "`mainPhotoUrl` TEXT NOT NULL, " +
                                "`photosUrl` TEXT NOT NULL, " + // Storing List<String> as TEXT (you need converters)
                                "`collegeName` TEXT NOT NULL, " +
                                "`collegeId` TEXT NOT NULL, " +
                                "`interests` TEXT NOT NULL, " + // Storing List<String> as TEXT (you need converters)
                                "PRIMARY KEY(`id`))"
                    )
                    Log.d("DatabaseMigration", "Migration from 1 to 2 completed successfully")
                } catch (e: Exception) {
                    Log.e("DatabaseMigration", "Error during migration: ${e.message}", e)
                }

                Log.d("DatabaseMigration", "Migration from 1 to 2 completed successfully.")

            }
        }
    }
}

