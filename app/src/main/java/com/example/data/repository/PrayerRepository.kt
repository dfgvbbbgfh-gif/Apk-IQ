package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.local.AthanDao
import com.example.data.local.PrayerScheduleEntity
import com.example.data.remote.AlAdhanApi
import com.example.domain.PrayerTimeCalculator
import com.example.model.AppSettings
import com.example.model.DailyPrayerSchedule
import com.example.model.PrayerTimeEntry
import com.example.model.PrayerType
import java.util.Calendar
import java.util.Locale

class PrayerRepository(
    private val context: Context,
    private val dao: AthanDao,
    private val alAdhanApi: AlAdhanApi
) {

    suspend fun getScheduleForDate(
        settings: AppSettings,
        year: Int,
        month1Based: Int,
        day: Int,
        tryOnlineSync: Boolean = true
    ): DailyPrayerSchedule {
        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month1Based, day)
        val locationId = if (settings.useGpsLocation) {
            String.format(Locale.US, "gps_%.2f_%.2f", settings.latitude, settings.longitude)
        } else {
            settings.selectedCityId
        }
        val cacheKey = "${dateKey}_${locationId}_${settings.calculationMethod.id}_${settings.asrMadhhab.id}"

        // 1. Check Room cache first
        val cached = dao.getSchedule(cacheKey)
        if (cached != null) {
            val schedule = entityToSchedule(cached, year, month1Based, day, settings)
            if (tryOnlineSync && !cached.isSyncedOnline && isOnline()) {
                return syncFromRemoteOrFallback(cacheKey, year, month1Based, day, settings, schedule)
            }
            return schedule
        }

        // 2. Compute offline immediately with astronomical precision
        val computed = PrayerTimeCalculator.calculateForDate(
            year = year,
            month1Based = month1Based,
            day = day,
            latitude = settings.latitude,
            longitude = settings.longitude,
            cityTitle = settings.displayLocation,
            method = settings.calculationMethod,
            madhhab = settings.asrMadhhab,
            enabledMap = settings.enabledPrayers,
            masterEnabled = settings.masterAlarmEnabled
        )
        dao.upsertSchedule(scheduleToEntity(cacheKey, computed))

        // 3. Optionally refine & mark synced if internet is available
        if (tryOnlineSync && isOnline()) {
            return syncFromRemoteOrFallback(cacheKey, year, month1Based, day, settings, computed)
        }
        return computed
    }

    private suspend fun syncFromRemoteOrFallback(
        cacheKey: String,
        year: Int,
        month1Based: Int,
        day: Int,
        settings: AppSettings,
        fallback: DailyPrayerSchedule
    ): DailyPrayerSchedule {
        return try {
            val ddMmYyyy = String.format(Locale.US, "%02d-%02d-%04d", day, month1Based, year)
            val school = if (settings.asrMadhhab.shadowFactor == 2) 1 else 0
            val resp = alAdhanApi.getTimings(
                dateDDMMYYYY = ddMmYyyy,
                latitude = settings.latitude,
                longitude = settings.longitude,
                method = settings.calculationMethod.aladhanId,
                school = school
            )
            val t = resp.data?.timings ?: return fallback
            val entity = PrayerScheduleEntity(
                cacheKey = cacheKey,
                dateKey = fallback.dateKey,
                cityTitle = settings.displayLocation,
                latitude = settings.latitude,
                longitude = settings.longitude,
                fajr24 = cleanHhMm(t.Fajr),
                sunrise24 = cleanHhMm(t.Sunrise),
                dhuhr24 = cleanHhMm(t.Dhuhr),
                asr24 = cleanHhMm(t.Asr),
                maghrib24 = cleanHhMm(t.Maghrib),
                isha24 = cleanHhMm(t.Isha),
                isSyncedOnline = true,
                updatedAtMillis = System.currentTimeMillis()
            )
            dao.upsertSchedule(entity)
            entityToSchedule(entity, year, month1Based, day, settings)
        } catch (_: Exception) {
            fallback
        }
    }

    private fun cleanHhMm(raw: String): String {
        val part = raw.trim().substringBefore(" ")
        val pieces = part.split(":")
        val h = pieces.getOrNull(0)?.toIntOrNull() ?: 0
        val m = pieces.getOrNull(1)?.toIntOrNull() ?: 0
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    private fun scheduleToEntity(cacheKey: String, schedule: DailyPrayerSchedule): PrayerScheduleEntity {
        fun find24(type: PrayerType) = schedule.entries.first { it.type == type }.formatted24
        return PrayerScheduleEntity(
            cacheKey = cacheKey,
            dateKey = schedule.dateKey,
            cityTitle = schedule.cityTitle,
            latitude = schedule.latitude,
            longitude = schedule.longitude,
            fajr24 = find24(PrayerType.FAJR),
            sunrise24 = find24(PrayerType.SUNRISE),
            dhuhr24 = find24(PrayerType.DHUHR),
            asr24 = find24(PrayerType.ASR),
            maghrib24 = find24(PrayerType.MAGHRIB),
            isha24 = find24(PrayerType.ISHA),
            isSyncedOnline = schedule.isSyncedOnline,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    private fun entityToSchedule(
        entity: PrayerScheduleEntity,
        year: Int,
        month1Based: Int,
        day: Int,
        settings: AppSettings
    ): DailyPrayerSchedule {
        val pairs = listOf(
            PrayerType.FAJR to entity.fajr24,
            PrayerType.SUNRISE to entity.sunrise24,
            PrayerType.DHUHR to entity.dhuhr24,
            PrayerType.ASR to entity.asr24,
            PrayerType.MAGHRIB to entity.maghrib24,
            PrayerType.ISHA to entity.isha24
        )
        val entries = pairs.map { (type, hhmm) ->
            val parts = hhmm.split(":")
            val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val cal = Calendar.getInstance(PrayerTimeCalculator.iraqTimeZone).apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month1Based - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, h)
                set(Calendar.MINUTE, m)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val alarmOn = settings.masterAlarmEnabled && (settings.enabledPrayers[type] ?: type.isObligatoryPrayer)
            PrayerTimeEntry(
                type = type,
                hour24 = h,
                minute = m,
                epochMillis = cal.timeInMillis,
                formatted24 = hhmm,
                formatted12 = PrayerTimeCalculator.format12HourArabic(h, m),
                isAlarmEnabled = alarmOn
            )
        }
        return DailyPrayerSchedule(
            dateKey = entity.dateKey,
            cityTitle = settings.displayLocation,
            latitude = entity.latitude,
            longitude = entity.longitude,
            entries = entries,
            isSyncedOnline = entity.isSyncedOnline
        )
    }

    fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
