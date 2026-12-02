package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PrayerScheduleEntity::class, SurahCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AthanDatabase : RoomDatabase() {
    abstract fun athanDao(): AthanDao

    companion object {
        @Volatile
        private var INSTANCE: AthanDatabase? = null

        fun getInstance(context: Context): AthanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AthanDatabase::class.java,
                    "athan_iraq_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
