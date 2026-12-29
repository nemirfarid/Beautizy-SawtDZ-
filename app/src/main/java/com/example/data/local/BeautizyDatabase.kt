package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AudioHistoryEntity::class, AuthorizedVoiceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BeautizyDatabase : RoomDatabase() {
    abstract fun audioHistoryDao(): AudioHistoryDao
    abstract fun authorizedVoiceDao(): AuthorizedVoiceDao

    companion object {
        @Volatile
        private var instance: BeautizyDatabase? = null

        fun getInstance(context: Context): BeautizyDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BeautizyDatabase::class.java,
                    "beautizy_sawt_studio.db"
                ).build().also { instance = it }
            }
        }
    }
}
