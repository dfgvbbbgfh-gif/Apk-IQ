package com.example.domain

import com.example.model.AsrMadhhab
import com.example.model.CalculationMethod
import com.example.model.DailyPrayerSchedule
import com.example.model.PrayerTimeEntry
import com.example.model.PrayerType
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    val iraqTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Baghdad")

    fun calculateForDate(
        year: Int,
        month1Based: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        cityTitle: String,
        method: CalculationMethod,
        madhhab: AsrMadhhab,
        enabledMap: Map<PrayerType, Boolean>,
        masterEnabled: Boolean
    ): DailyPrayerSchedule {
        val tzOffsetHours = iraqTimeZone.rawOffset / 3_600_000.0
        val jd = julianDay(year, month1Based, day) - longitude / (15.0 * 24.0)

        val (declination, eqTime) = sunPosition(jd)

        // Dhuhr (Solar Noon) in local hours
        val dhuhrTime = 12.0 + tzOffsetHours - (longitude / 15.0) - (eqTime / 60.0)

        // Sunrise & Sunset (0.833 degrees for atmospheric refraction + solar radius)
        val sunriseDiff = hourAngleTimeDiff(latitude, declination, 0.833)
        val sunriseTime = dhuhrTime - sunriseDiff
        val maghribTime = dhuhrTime + sunriseDiff

        // Fajr
        val fajrDiff = hourAngleTimeDiff(latitude, declination, method.fajrAngle)
        val fajrTime = dhuhrTime - fajrDiff

        // Asr
        val asrAngle = Math.toDegrees(
            atan(1.0 / (madhhab.shadowFactor + tan(Math.toRadians(kotlin.math.abs(latitude - declination)))))
        )
        val asrDiff = hourAngleTimeDiff(latitude, declination, -asrAngle)
        val asrTime = dhuhrTime + asrDiff

        // Isha
        val ishaTime = if (method.ishaMinutesAfterMaghrib != null) {
            maghribTime + (method.ishaMinutesAfterMaghrib / 60.0)
        } else {
            val ishaDiff = hourAngleTimeDiff(latitude, declination, method.ishaAngle)
            dhuhrTime + ishaDiff
        }

        val rawTimes = listOf(
            PrayerType.FAJR to fajrTime,
            PrayerType.SUNRISE to sunriseTime,
            PrayerType.DHUHR to dhuhrTime,
            PrayerType.ASR to asrTime,
            PrayerType.MAGHRIB to maghribTime,
            PrayerType.ISHA to ishaTime
        )

        val entries = rawTimes.map { (type, decimalHours) ->
            val totalMinutes = ((decimalHours % 24.0 + 24.0) % 24.0 * 60.0).roundToInt()
            val hour24 = (totalMinutes / 60) % 24
            val minute = totalMinutes % 60
            val cal = Calendar.getInstance(iraqTimeZone).apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month1Based - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, hour24)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val isAlarm = masterEnabled && (enabledMap[type] ?: type.isObligatoryPrayer)
            PrayerTimeEntry(
                type = type,
                hour24 = hour24,
                minute = minute,
                epochMillis = cal.timeInMillis,
                formatted24 = String.format(Locale.US, "%02d:%02d", hour24, minute),
                formatted12 = format12HourArabic(hour24, minute),
                isAlarmEnabled = isAlarm
            )
        }

        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month1Based, day)
        return DailyPrayerSchedule(
            dateKey = dateKey,
            cityTitle = cityTitle,
            latitude = latitude,
            longitude = longitude,
            entries = entries,
            isSyncedOnline = false
        )
    }

    fun format12HourArabic(hour24: Int, minute: Int): String {
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when (val h = hour24 % 12) {
            0 -> 12
            else -> h
        }
        return String.format(Locale.US, "%02d:%02d %s", hour12, minute, period)
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))

        val e = 23.439 - 0.00000036 * d
        val ra = atan2(cosDeg(e) * sinDeg(l), cosDeg(l)) * 180.0 / Math.PI / 15.0
        val eqTime = (q / 15.0 - fixHour(ra)) * 60.0
        val decl = asin(sinDeg(e) * sinDeg(l)) * 180.0 / Math.PI
        return decl to eqTime
    }

    private fun hourAngleTimeDiff(latitude: Double, declination: Double, angleBelowHorizon: Double): Double {
        val num = -sinDeg(angleBelowHorizon) - sinDeg(latitude) * sinDeg(declination)
        val den = cosDeg(latitude) * cosDeg(declination)
        val cosVal = (num / den).coerceIn(-1.0, 1.0)
        return acos(cosVal) * 180.0 / Math.PI / 15.0
    }

    private fun sinDeg(deg: Double) = sin(Math.toRadians(deg))
    private fun cosDeg(deg: Double) = cos(Math.toRadians(deg))

    private fun fixAngle(a: Double): Double {
        var res = a % 360.0
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h % 24.0
        if (res < 0) res += 24.0
        return res
    }
}
