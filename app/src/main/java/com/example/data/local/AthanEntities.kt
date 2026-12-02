package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_schedules")
data class PrayerScheduleEntity(
    @PrimaryKey val cacheKey: String, // e.g. "2026-12-06_diyala_baqubah_iraqi_shafi"
    val dateKey: String,
    val cityTitle: String,
    val latitude: Double,
    val longitude: Double,
    val fajr24: String,
    val sunrise24: String,
    val dhuhr24: String,
    val asr24: String,
    val maghrib24: String,
    val isha24: String,
    val isSyncedOnline: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "surah_cache")
data class SurahCacheEntity(
    @PrimaryKey val surahNumber: Int,
    val serializedAyahs: String,
    val cachedAtMillis: Long
)
