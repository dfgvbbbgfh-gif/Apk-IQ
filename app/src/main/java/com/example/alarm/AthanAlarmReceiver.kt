package com.example.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.AthanIraqApp
import com.example.MainActivity
import com.example.R
import com.example.model.AlertTone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AthanAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "الصلاة"
        val prayerOrdinal = intent.getIntExtra(EXTRA_PRAYER_ORDINAL, 0)
        val alarmKind = intent.getStringExtra(EXTRA_ALARM_KIND) ?: KIND_ATHAN
        val cityTitle = intent.getStringExtra(EXTRA_CITY_TITLE) ?: "ديالى - بعقوبة"
        val muadhinId = intent.getStringExtra(EXTRA_MUADHIN_ID) ?: "baghdad"
        val toneId = intent.getStringExtra(EXTRA_TONE_ID) ?: AlertTone.SOFT_CHIME.id
        val preMinutes = intent.getIntExtra(EXTRA_PRE_MINUTES, 5)
        val dailyRepeat = intent.getBooleanExtra(EXTRA_DAILY_REPEAT, true)

        if (alarmKind == KIND_ATHAN) {
            val serviceIntent = Intent(context, AthanPlaybackService::class.java).apply {
                action = AthanPlaybackService.ACTION_START_ATHAN
                putExtra(EXTRA_PRAYER_NAME, prayerName)
                putExtra(EXTRA_CITY_TITLE, cityTitle)
                putExtra(EXTRA_MUADHIN_ID, muadhinId)
            }
            ContextCompat.startForegroundService(context, serviceIntent)
        } else {
            showPreAthanNotification(context, prayerName, prayerOrdinal, cityTitle, preMinutes)
            val app = context.applicationContext as? AthanIraqApp
            app?.audioPlayer?.playAlertTone(AlertTone.fromId(toneId))
        }

        if (dailyRepeat) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val app = context.applicationContext as? AthanIraqApp
                    if (app != null) {
                        val settings = app.settingsRepository.settingsFlow.first()
                        app.alarmScheduler.rescheduleAll(settings)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private fun showPreAthanNotification(
        context: Context,
        prayerName: String,
        prayerOrdinal: Int,
        cityTitle: String,
        preMinutes: Int
    ) {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            200 + prayerOrdinal,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, AthanIraqApp.CHANNEL_ATHAN_ALARMS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("اقترب موعد صلاة $prayerName")
            .setContentText("متبقي $preMinutes دقائق على الأذان في $cityTitle")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        val nm = context.getSystemService(NotificationManager::class.java)
        nm?.notify(3000 + prayerOrdinal, notification)
    }

    companion object {
        const val KIND_ATHAN = "kind_athan"
        const val KIND_PRE_ATHAN = "kind_pre_athan"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_ORDINAL = "extra_prayer_ordinal"
        const val EXTRA_ALARM_KIND = "extra_alarm_kind"
        const val EXTRA_CITY_TITLE = "extra_city_title"
        const val EXTRA_MUADHIN_ID = "extra_muadhin_id"
        const val EXTRA_TONE_ID = "extra_tone_id"
        const val EXTRA_PRE_MINUTES = "extra_pre_minutes"
        const val EXTRA_DAILY_REPEAT = "extra_daily_repeat"
    }
}
