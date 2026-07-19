package com.ervanurtemel.securenotvault

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Defines which database table (Entity) Room will use
@Database(entities = [NoteModel::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // DAO is the bridge between the application and the database.
    abstract fun noteDao(): NoteDao


    // We do not write the entire database logic in this class.
    // We only define the rules.
    // Room library handles the file management and database operations.
    // This class is abstract because Room needs to inherit from it.
    companion object {

        // Multiple operations (Threads) can run at the same time on a phone.
        // Volatile ensures that the latest value is always read from memory
        // and prevents conflicts with outdated data.
        @Volatile
        private var INSTANCE: AppDatabase? = null


        // Safe database initializer that can be called from anywhere in the application.
        fun getDatabase(context: Context): AppDatabase {

            // If the database instance already exists, return it.
            // Otherwise, create a new one.
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "secure_notes_vault.db"
                )

                    // Prevents old data corruption if the database structure changes
                    // in future versions.
                    .fallbackToDestructiveMigration()

                    .build()


                INSTANCE = instance
                instance
            }
        }
    }
}