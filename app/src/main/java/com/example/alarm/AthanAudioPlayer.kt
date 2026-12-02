package com.example.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.R
import com.example.model.AlertTone
import com.example.model.MuadhinVoice
import com.example.model.QuranReciter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val activeQuranSurah: Int? = null,
    val activePreviewLabel: String? = null,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null
)

class AthanAudioPlayer(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Main)
    private val httpClient = OkHttpClient()
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun playAlertTone(tone: AlertTone) {
        stop()
        val rawRes = when (tone) {
            AlertTone.SOFT_CHIME -> R.raw.tone_soft_chime
            AlertTone.ISLAMIC_BELL -> R.raw.tone_islamic_bell
            AlertTone.TAKBIR_CHIME -> R.raw.tone_takbir_chime
        }
        playRawResource(rawRes, label = tone.arabicName)
    }

    fun previewMuadhin(voice: MuadhinVoice) {
        stop()
        val cachedFile = File(context.filesDir, "athan_${voice.id}.mp3")
        if (cachedFile.exists() && cachedFile.length() > 1024L) {
            playFilePath(cachedFile.absolutePath, label = voice.arabicName)
            return
        }
        val rawRes = when (voice) {
            MuadhinVoice.BAGHDAD, MuadhinVoice.ABDULBASIT -> R.raw.athan_baghdad
            MuadhinVoice.MAKKAH, MuadhinVoice.AFASY -> R.raw.athan_makkah
        }
        playRawResource(rawRes, label = voice.arabicName)

        // Opportunistically cache full MP3 in background when online for future alarms
        val remoteUrl = voice.remoteUrl
        if (remoteUrl != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    val req = Request.Builder().url(remoteUrl).build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            resp.body?.bytes()?.let { bytes ->
                                if (bytes.size > 4096) {
                                    cachedFile.writeBytes(bytes)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fun playQuranSurah(surahNumber: Int, reciter: QuranReciter) {
        stop()
        val url = reciter.audioUrlForSurah(surahNumber)
        _state.value = AudioPlaybackState(
            isPlaying = false,
            isBuffering = true,
            activeQuranSurah = surahNumber
        )
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { mp ->
                    mp.start()
                    _state.value = AudioPlaybackState(
                        isPlaying = true,
                        isBuffering = false,
                        activeQuranSurah = surahNumber,
                        positionMs = 0,
                        durationMs = mp.duration.coerceAtLeast(0)
                    )
                    startProgressTicker()
                }
                setOnCompletionListener {
                    stop()
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = AudioPlaybackState(
                        errorMessage = "تعذر تشغيل التلاوة الصوتية، تأكد من اتصال الإنترنت."
                    )
                    true
                }
                prepareAsync()
            }
        } catch (_: Exception) {
            _state.value = AudioPlaybackState(
                errorMessage = "تعذر تشغيل التلاوة الصوتية، تأكد من اتصال الإنترنت."
            )
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        if (mp.isPlaying) {
            mp.pause()
            _state.value = _state.value.copy(isPlaying = false)
        } else {
            mp.start()
            _state.value = _state.value.copy(isPlaying = true)
            startProgressTicker()
        }
    }

    fun seekTo(positionMs: Int) {
        mediaPlayer?.let { mp ->
            runCatching {
                mp.seekTo(positionMs)
                _state.value = _state.value.copy(positionMs = positionMs)
            }
        }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        mediaPlayer?.runCatching {
            if (isPlaying) stop()
            release()
        }
        mediaPlayer = null
        _state.value = AudioPlaybackState()
    }

    private fun playRawResource(rawResId: Int, label: String) {
        try {
            mediaPlayer = MediaPlayer.create(context, rawResId)?.apply {
                setOnCompletionListener { stop() }
                start()
                _state.value = AudioPlaybackState(
                    isPlaying = true,
                    activePreviewLabel = label,
                    durationMs = duration.coerceAtLeast(0)
                )
            }
        } catch (_: Exception) {
            _state.value = AudioPlaybackState(errorMessage = "تعذر تشغيل الصوت")
        }
    }

    private fun playFilePath(path: String, label: String) {
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(path)
                setOnPreparedListener { mp ->
                    mp.start()
                    _state.value = AudioPlaybackState(
                        isPlaying = true,
                        activePreviewLabel = label,
                        durationMs = mp.duration.coerceAtLeast(0)
                    )
                }
                setOnCompletionListener { stop() }
                prepareAsync()
            }
        } catch (_: Exception) {
            _state.value = AudioPlaybackState(errorMessage = "تعذر تشغيل الصوت")
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val mp = mediaPlayer ?: break
                val playing = runCatching { mp.isPlaying }.getOrDefault(false)
                if (!playing) break
                _state.value = _state.value.copy(
                    positionMs = runCatching { mp.currentPosition }.getOrDefault(0),
                    durationMs = runCatching { mp.duration }.getOrDefault(0)
                )
                delay(500L)
            }
        }
    }
}
