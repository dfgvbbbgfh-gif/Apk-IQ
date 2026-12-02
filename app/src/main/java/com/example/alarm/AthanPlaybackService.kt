package com.example.alarm

import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.AthanIraqApp
import com.example.MainActivity
import com.example.R
import com.example.model.MuadhinVoice
import java.io.File

class AthanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ATHAN) {
            stopPlaybackAndSelf()
            return START_NOT_STICKY
        }

        val prayerName = intent?.getStringExtra(AthanAlarmReceiver.EXTRA_PRAYER_NAME) ?: "الصلاة"
        val cityTitle = intent?.getStringExtra(AthanAlarmReceiver.EXTRA_CITY_TITLE) ?: "ديالى - بعقوبة"
        val muadhinId = intent?.getStringExtra(AthanAlarmReceiver.EXTRA_MUADHIN_ID) ?: MuadhinVoice.BAGHDAD.id
        val voice = MuadhinVoice.fromId(muadhinId)

        startForeground(NOTIFICATION_ID, buildNotification(prayerName, cityTitle, voice.arabicName))
        startAthanAudio(voice)
        return START_NOT_STICKY
    }

    private fun buildNotification(prayerName: String, cityTitle: String, muadhinName: String) =
        run {
            val openIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPi = PendingIntent.getActivity(
                this,
                10,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val stopIntent = Intent(this, AthanPlaybackService::class.java).apply {
                action = ACTION_STOP_ATHAN
            }
            val stopPi = PendingIntent.getService(
                this,
                11,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            NotificationCompat.Builder(this, AthanIraqApp.CHANNEL_ATHAN_ALARMS)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("حان الآن موعد أذان $prayerName")
                .setContentText("$cityTitle • $muadhinName")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setOngoing(true)
                .setContentIntent(openPi)
                .addAction(0, getString(R.string.stop_athan), stopPi)
                .build()
        }

    private fun startAthanAudio(voice: MuadhinVoice) {
        releasePlayer()
        val cachedMp3 = File(filesDir, "athan_${voice.id}.mp3")
        if (cachedMp3.exists() && cachedMp3.length() > 1024L) {
            try {
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(cachedMp3.absolutePath)
                    setOnCompletionListener { stopPlaybackAndSelf() }
                    setOnErrorListener { _, _, _ ->
                        playBundledOfflineAthan(voice)
                        true
                    }
                    prepareAsync()
                    setOnPreparedListener { start() }
                }
                return
            } catch (_: Exception) {
                // Fall back to offline WAV below
            }
        }
        playBundledOfflineAthan(voice)
    }

    private fun playBundledOfflineAthan(voice: MuadhinVoice) {
        releasePlayer()
        val rawRes = when (voice) {
            MuadhinVoice.BAGHDAD, MuadhinVoice.ABDULBASIT -> R.raw.athan_baghdad
            MuadhinVoice.MAKKAH, MuadhinVoice.AFASY -> R.raw.athan_makkah
        }
        try {
            mediaPlayer = MediaPlayer.create(this, rawRes)?.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setOnCompletionListener { stopPlaybackAndSelf() }
                start()
            }
            if (mediaPlayer == null) {
                stopPlaybackAndSelf()
            }
        } catch (_: Exception) {
            stopPlaybackAndSelf()
        }
    }

    private fun releasePlayer() {
        mediaPlayer?.runCatching {
            if (isPlaying) stop()
            release()
        }
        mediaPlayer = null
    }

    private fun stopPlaybackAndSelf() {
        releasePlayer()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        releasePlayer()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_ATHAN = "com.example.action.START_ATHAN"
        const val ACTION_STOP_ATHAN = "com.example.action.STOP_ATHAN"
        private const val NOTIFICATION_ID = 4001
    }
}
