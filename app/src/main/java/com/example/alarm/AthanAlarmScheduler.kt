package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.domain.PrayerTimeCalculator
import com.example.model.AppSettings
import com.example.model.PrayerType
import java.util.Calendar

class AthanAlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun rescheduleAll(settings: AppSettings) {
        cancelAll()
        if (!settings.masterAlarmEnabled) return

        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance(PrayerTimeCalculator.iraqTimeZone)

        // Check today and tomorrow so each enabled prayer always has its next upcoming alarm armed
        val todaySchedule = PrayerTimeCalculator.calculateForDate(
            year = cal.get(Calendar.YEAR),
            month1Based = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = settings.latitude,
            longitude = settings.longitude,
            cityTitle = settings.displayLocation,
            method = settings.calculationMethod,
            madhhab = settings.asrMadhhab,
            enabledMap = settings.enabledPrayers,
            masterEnabled = settings.masterAlarmEnabled
        )

        cal.add(Calendar.DAY_OF_MONTH, 1)
        val tomorrowSchedule = PrayerTimeCalculator.calculateForDate(
            year = cal.get(Calendar.YEAR),
            month1Based = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = settings.latitude,
            longitude = settings.longitude,
            cityTitle = settings.displayLocation,
            method = settings.calculationMethod,
            madhhab = settings.asrMadhhab,
            enabledMap = settings.enabledPrayers,
            masterEnabled = settings.masterAlarmEnabled
        )

        PrayerType.entries.forEach { type ->
            val enabled = settings.enabledPrayers[type] ?: type.isObligatoryPrayer
            if (!enabled) return@forEach

            val todayEntry = todaySchedule.entries.first { it.type == type }
            val tomorrowEntry = tomorrowSchedule.entries.first { it.type == type }

            val targetEntry = if (todayEntry.epochMillis > now + 2_000L) todayEntry else tomorrowEntry
            scheduleSingleAlarm(
                triggerAtMillis = targetEntry.epochMillis,
                requestCode = athanRequestCode(type),
                prayerType = type,
                alarmKind = AthanAlarmReceiver.KIND_ATHAN,
                cityTitle = settings.displayLocation,
                muadhinId = settings.muadhinVoice.id,
                toneId = settings.alertTone.id,
                preMinutes = settings.preAthanMinutes,
                dailyRepeat = settings.dailyRepeatEnabled
            )

            if (settings.preAthanMinutes > 0) {
                val preMillisToday = todayEntry.epochMillis - settings.preAthanMinutes * 60_000L
                val preMillisTomorrow = tomorrowEntry.epochMillis - settings.preAthanMinutes * 60_000L
                val preTarget = if (preMillisToday > now + 2_000L) preMillisToday else preMillisTomorrow
                scheduleSingleAlarm(
                    triggerAtMillis = preTarget,
                    requestCode = preAthanRequestCode(type),
                    prayerType = type,
                    alarmKind = AthanAlarmReceiver.KIND_PRE_ATHAN,
                    cityTitle = settings.displayLocation,
                    muadhinId = settings.muadhinVoice.id,
                    toneId = settings.alertTone.id,
                    preMinutes = settings.preAthanMinutes,
                    dailyRepeat = settings.dailyRepeatEnabled
                )
            }
        }
    }

    fun cancelAll() {
        PrayerType.entries.forEach { type ->
            cancelPending(athanRequestCode(type))
            cancelPending(preAthanRequestCode(type))
        }
    }

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    private fun scheduleSingleAlarm(
        triggerAtMillis: Long,
        requestCode: Int,
        prayerType: PrayerType,
        alarmKind: String,
        cityTitle: String,
        muadhinId: String,
        toneId: String,
        preMinutes: Int,
        dailyRepeat: Boolean
    ) {
        val intent = Intent(context, AthanAlarmReceiver::class.java).apply {
            putExtra(AthanAlarmReceiver.EXTRA_PRAYER_NAME, prayerType.arabicName)
            putExtra(AthanAlarmReceiver.EXTRA_PRAYER_ORDINAL, prayerType.ordinal)
            putExtra(AthanAlarmReceiver.EXTRA_ALARM_KIND, alarmKind)
            putExtra(AthanAlarmReceiver.EXTRA_CITY_TITLE, cityTitle)
            putExtra(AthanAlarmReceiver.EXTRA_MUADHIN_ID, muadhinId)
            putExtra(AthanAlarmReceiver.EXTRA_TONE_ID, toneId)
            putExtra(AthanAlarmReceiver.EXTRA_PRE_MINUTES, preMinutes)
            putExtra(AthanAlarmReceiver.EXTRA_DAILY_REPEAT, dailyRepeat)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun cancelPending(requestCode: Int) {
        val intent = Intent(context, AthanAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun athanRequestCode(type: PrayerType) = 1000 + type.ordinal * 10
    private fun preAthanRequestCode(type: PrayerType) = 1000 + type.ordinal * 10 + 1
}
