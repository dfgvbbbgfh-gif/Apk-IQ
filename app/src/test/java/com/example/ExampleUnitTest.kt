package com.example

import com.example.domain.PrayerTimeCalculator
import com.example.domain.QiblaCalculator
import com.example.model.AsrMadhhab
import com.example.model.CalculationMethod
import com.example.model.IraqiLocations
import com.example.model.PrayerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun baqubahPrayerTimesAreAccurateAndChronological() {
        val baqubah = IraqiLocations.defaultCity
        val schedule = PrayerTimeCalculator.calculateForDate(
            year = 2026,
            month1Based = 12,
            day = 6,
            latitude = baqubah.latitude,
            longitude = baqubah.longitude,
            cityTitle = baqubah.displayTitle,
            method = CalculationMethod.IRAQI_ENDOWMENT,
            madhhab = AsrMadhhab.SHAFI,
            enabledMap = PrayerType.entries.associateWith { true },
            masterEnabled = true
        )

        assertEquals(6, schedule.entries.size)
        val times = schedule.entries.map { it.hour24 * 60 + it.minute }
        for (i in 0 until times.lastIndex) {
            assertTrue("Expected prayer ${i + 1} after prayer $i", times[i] < times[i + 1])
        }

        val fajr = schedule.entries.first { it.type == PrayerType.FAJR }
        val dhuhr = schedule.entries.first { it.type == PrayerType.DHUHR }
        val maghrib = schedule.entries.first { it.type == PrayerType.MAGHRIB }
        assertTrue("Fajr hour expected around 5 AM, got ${fajr.formatted24}", fajr.hour24 == 5)
        assertTrue("Dhuhr hour expected around 11 AM, got ${dhuhr.formatted24}", dhuhr.hour24 == 11)
        assertTrue("Maghrib hour expected around 16-17, got ${maghrib.formatted24}", maghrib.hour24 in 16..17)
    }

    @Test
    fun baqubahQiblaBearingAndDistanceAreValid() {
        val baqubah = IraqiLocations.defaultCity
        val bearing = QiblaCalculator.calculateQiblaBearing(baqubah.latitude, baqubah.longitude)
        val distanceKm = QiblaCalculator.calculateDistanceToMakkahKm(baqubah.latitude, baqubah.longitude)

        assertTrue("Qibla bearing from Baqubah should be SSW (~198°), got $bearing", bearing in 195.0..202.0)
        assertTrue("Distance from Baqubah to Makkah should be ~1440 km, got $distanceKm", distanceKm in 1350.0..1550.0)
    }
}
