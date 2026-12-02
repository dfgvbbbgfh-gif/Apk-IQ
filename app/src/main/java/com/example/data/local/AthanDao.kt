package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AthanDao {
    @Query("SELECT * FROM prayer_schedules WHERE cacheKey = :cacheKey LIMIT 1")
    fun observeSchedule(cacheKey: String): Flow<PrayerScheduleEntity?>

    @Query("SELECT * FROM prayer_schedules WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getSchedule(cacheKey: String): PrayerScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(entity: PrayerScheduleEntity)

    @Query("SELECT * FROM surah_cache WHERE surahNumber = :surahNumber LIMIT 1")
    suspend fun getCachedSurah(surahNumber: Int): SurahCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSurah(entity: SurahCacheEntity)
}
