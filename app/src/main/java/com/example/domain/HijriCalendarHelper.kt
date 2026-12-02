package com.example.domain

import android.icu.util.Calendar as IcuCalendar
import android.icu.util.IslamicCalendar
import android.icu.util.TimeZone as IcuTimeZone
import com.example.model.HijriCalendarDay
import com.example.model.HijriEvent
import java.util.Calendar
import java.util.Locale

object HijriCalendarHelper {

    val hijriMonthsArabic = listOf(
        "محرم",
        "صفر",
        "ربيع الأول",
        "ربيع الآخر",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوال",
        "ذو القعدة",
        "ذو الحجة"
    )

    val gregorianMonthsArabic = listOf(
        "كانون الثاني",
        "شباط",
        "آذار",
        "نيسان",
        "أيار",
        "حزيران",
        "تموز",
        "آب",
        "أيلول",
        "تشرين الأول",
        "تشرين الثاني",
        "كانون الأول"
    )

    val weekdaysArabic = mapOf(
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة",
        Calendar.SATURDAY to "السبت"
    )

    val islamicEvents: List<HijriEvent> = listOf(
        HijriEvent(1, 1, "رأس السنة الهجرية", "بداية العام الهجري الجديد"),
        HijriEvent(1, 10, "يوم عاشوراء", "العاشر من محرم - يوم عظيم يستحب صيامه"),
        HijriEvent(3, 12, "المولد النبوي الشريف", "ذكرى ولادة النبي محمد صلى الله عليه وسلم"),
        HijriEvent(7, 27, "ليلة الإسراء والمعراج", "ذكرى معجزة الإسراء والمعراج"),
        HijriEvent(8, 15, "ليلة النصف من شعبان", "ليلة مباركة للدعاء والاستغفار"),
        HijriEvent(9, 1, "بداية شهر رمضان المبارك", "أول أيام شهر الصيام والقرآن"),
        HijriEvent(9, 27, "ليلة القدر (المرجوة)", "خير من ألف شهر - أكثروا من الدعاء"),
        HijriEvent(10, 1, "عيد الفطر المبارك", "أول أيام عيد الفطر السعيد"),
        HijriEvent(12, 9, "يوم عرفة", "أفضل أيام السنة ويستحب صيامه لغير الحاج"),
        HijriEvent(12, 10, "عيد الأضحى المبارك", "أول أيام عيد الأضحى السعيد")
    )

    data class DateSummary(
        val weekdayArabic: String,
        val gregorianNumeric: String,
        val gregorianFullArabic: String,
        val hijriDay: Int,
        val hijriMonth1Based: Int,
        val hijriMonthName: String,
        val hijriYear: Int,
        val hijriFullArabic: String
    )

    fun getCurrentDateSummary(timeMillis: Long = System.currentTimeMillis()): DateSummary {
        val gCal = Calendar.getInstance(PrayerTimeCalculator.iraqTimeZone).apply {
            timeInMillis = timeMillis
        }
        val weekday = weekdaysArabic[gCal.get(Calendar.DAY_OF_WEEK)] ?: ""
        val gYear = gCal.get(Calendar.YEAR)
        val gMonth = gCal.get(Calendar.MONTH) + 1
        val gDay = gCal.get(Calendar.DAY_OF_MONTH)

        val hCal = IslamicCalendar(IcuTimeZone.getTimeZone("Asia/Baghdad")).apply {
            calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
            setTimeInMillis(timeMillis)
        }
        val hYear = hCal.get(IcuCalendar.YEAR)
        val hMonth = hCal.get(IcuCalendar.MONTH) + 1
        val hDay = hCal.get(IcuCalendar.DAY_OF_MONTH)
        val hMonthName = hijriMonthsArabic.getOrElse(hMonth - 1) { "" }
        val gMonthName = gregorianMonthsArabic.getOrElse(gMonth - 1) { "" }

        return DateSummary(
            weekdayArabic = weekday,
            gregorianNumeric = String.format(Locale.US, "%04d/%02d/%02d", gYear, gMonth, gDay),
            gregorianFullArabic = "$weekday $gDay $gMonthName $gYear",
            hijriDay = hDay,
            hijriMonth1Based = hMonth,
            hijriMonthName = hMonthName,
            hijriYear = hYear,
            hijriFullArabic = "$hDay $hMonthName $hYear هـ"
        )
    }

    fun getHijriMonthDays(hijriYear: Int, hijriMonth1Based: Int): Pair<Int, List<HijriCalendarDay>> {
        val todaySummary = getCurrentDateSummary()
        val hCal = IslamicCalendar(IcuTimeZone.getTimeZone("Asia/Baghdad")).apply {
            calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
            set(IcuCalendar.YEAR, hijriYear)
            set(IcuCalendar.MONTH, hijriMonth1Based - 1)
            set(IcuCalendar.DAY_OF_MONTH, 1)
            set(IcuCalendar.HOUR_OF_DAY, 12)
            set(IcuCalendar.MINUTE, 0)
            set(IcuCalendar.SECOND, 0)
        }

        val firstDayOfWeek = hCal.get(IcuCalendar.DAY_OF_WEEK) // 1=Sunday..7=Saturday
        val startOffsetSaturdayFirst = when (firstDayOfWeek) {
            IcuCalendar.SATURDAY -> 0
            IcuCalendar.SUNDAY -> 1
            IcuCalendar.MONDAY -> 2
            IcuCalendar.TUESDAY -> 3
            IcuCalendar.WEDNESDAY -> 4
            IcuCalendar.THURSDAY -> 5
            IcuCalendar.FRIDAY -> 6
            else -> 0
        }

        val daysInMonth = hCal.getActualMaximum(IcuCalendar.DAY_OF_MONTH)
        val days = mutableListOf<HijriCalendarDay>()
        val gCal = Calendar.getInstance(PrayerTimeCalculator.iraqTimeZone)

        for (day in 1..daysInMonth) {
            hCal.set(IcuCalendar.DAY_OF_MONTH, day)
            gCal.timeInMillis = hCal.timeInMillis
            val isToday = (hijriYear == todaySummary.hijriYear &&
                hijriMonth1Based == todaySummary.hijriMonth1Based &&
                day == todaySummary.hijriDay)
            val events = islamicEvents.filter { it.hijriMonth == hijriMonth1Based && it.hijriDay == day }
            days.add(
                HijriCalendarDay(
                    hijriDay = day,
                    hijriMonth = hijriMonth1Based,
                    hijriYear = hijriYear,
                    gregorianDay = gCal.get(Calendar.DAY_OF_MONTH),
                    gregorianMonth = gCal.get(Calendar.MONTH) + 1,
                    gregorianYear = gCal.get(Calendar.YEAR),
                    isToday = isToday,
                    events = events
                )
            )
        }
        return startOffsetSaturdayFirst to days
    }
}
