package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.alarm.AthanAlarmScheduler
import com.example.alarm.AthanAudioPlayer
import com.example.data.local.AthanDatabase
import com.example.data.prefs.SettingsRepository
import com.example.data.remote.NetworkModule
import com.example.data.repository.LocationHelper
import com.example.data.repository.PrayerRepository
import com.example.data.repository.QuranRepository

class AthanIraqApp : Application() {

    lateinit var database: AthanDatabase
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var prayerRepository: PrayerRepository
        private set
    lateinit var quranRepository: QuranRepository
        private set
    lateinit var locationHelper: LocationHelper
        private set
    lateinit var alarmScheduler: AthanAlarmScheduler
        private set
    lateinit var audioPlayer: AthanAudioPlayer
        private set

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()

        database = AthanDatabase.getInstance(this)
        settingsRepository = SettingsRepository(this)
        prayerRepository = PrayerRepository(this, database.athanDao(), NetworkModule.alAdhanApi)
        quranRepository = QuranRepository(database.athanDao(), NetworkModule.alQuranApi)
        locationHelper = LocationHelper(this)
        alarmScheduler = AthanAlarmScheduler(this)
        audioPlayer = AthanAudioPlayer(this)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return

            val alarmChannel = NotificationChannel(
                CHANNEL_ATHAN_ALARMS,
                getString(R.string.alarm_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.alarm_channel_desc)
                enableVibration(true)
                setSound(null, null) // Audio handled by AthanPlaybackService / MediaPlayer
            }

            val playbackChannel = NotificationChannel(
                CHANNEL_PLAYBACK,
                getString(R.string.playback_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.playback_channel_desc)
                setSound(null, null)
            }

            nm.createNotificationChannel(alarmChannel)
            nm.createNotificationChannel(playbackChannel)
        }
    }

    companion object {
        const val CHANNEL_ATHAN_ALARMS = "athan_alarms_channel"
        const val CHANNEL_PLAYBACK = "athan_playback_channel"
    }
}
