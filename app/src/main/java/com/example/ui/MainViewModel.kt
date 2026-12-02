package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AthanIraqApp
import com.example.alarm.AthanAlarmReceiver
import com.example.alarm.AthanPlaybackService
import com.example.alarm.AudioPlaybackState
import com.example.data.repository.QuranRepository
import com.example.domain.AdhkarAndDuasData
import com.example.domain.HijriCalendarHelper
import com.example.domain.PrayerTimeCalculator
import com.example.domain.QiblaCalculator
import com.example.model.AlertTone
import com.example.model.AppSettings
import com.example.model.AsrMadhhab
import com.example.model.AyahItem
import com.example.model.CalculationMethod
import com.example.model.DailyPrayerSchedule
import com.example.model.FontSizeOption
import com.example.model.MuadhinVoice
import com.example.model.PrayerTimeEntry
import com.example.model.PrayerType
import com.example.model.QuranReciter
import com.example.model.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

data class NextPrayerStatus(
    val prayer: PrayerTimeEntry,
    val remainingMillis: Long,
    val formattedRemaining: String
)

data class QuranUiState(
    val selectedSurahNumber: Int? = null,
    val ayahs: List<AyahItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isFromCache: Boolean = false,
    val selectedReciter: QuranReciter = QuranReciter.ALAFASY
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as AthanIraqApp
    private val settingsRepo = app.settingsRepository
    private val prayerRepo = app.prayerRepository
    private val quranRepo = app.quranRepository
    private val locationHelper = app.locationHelper
    private val alarmScheduler = app.alarmScheduler
    val audioPlayer = app.audioPlayer

    val settings: StateFlow<AppSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    val tasbeehState: StateFlow<Triple<Int, Int, Int>> = settingsRepo.tasbeehStateFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, Triple(0, 0, 0))

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _todaySchedule = MutableStateFlow<DailyPrayerSchedule?>(null)
    val todaySchedule: StateFlow<DailyPrayerSchedule?> = _todaySchedule.asStateFlow()

    private val _tomorrowSchedule = MutableStateFlow<DailyPrayerSchedule?>(null)

    private val _dateSummary = MutableStateFlow(HijriCalendarHelper.getCurrentDateSummary())
    val dateSummary: StateFlow<HijriCalendarHelper.DateSummary> = _dateSummary.asStateFlow()

    private val _nextPrayer = MutableStateFlow<NextPrayerStatus?>(null)
    val nextPrayer: StateFlow<NextPrayerStatus?> = _nextPrayer.asStateFlow()

    private val _quranUiState = MutableStateFlow(QuranUiState())
    val quranUiState: StateFlow<QuranUiState> = _quranUiState.asStateFlow()

    private val _dhikrProgress = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val dhikrProgress: StateFlow<Map<Int, Int>> = _dhikrProgress.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isUpdatingGps = MutableStateFlow(false)
    val isUpdatingGps: StateFlow<Boolean> = _isUpdatingGps.asStateFlow()

    private var lastCalculatedDayKey: String = ""

    init {
        startClockTicker()
        observeSettingsAndRefreshSchedule()
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                _nowMillis.value = now
                val cal = Calendar.getInstance(PrayerTimeCalculator.iraqTimeZone).apply {
                    timeInMillis = now
                }
                val dayKey = String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH)
                )
                if (dayKey != lastCalculatedDayKey && lastCalculatedDayKey.isNotEmpty()) {
                    _dateSummary.value = HijriCalendarHelper.getCurrentDateSummary(now)
                    refreshSchedules(settings.value)
                }
                updateNextPrayer(now)
                delay(1000L)
            }
        }
    }

    private fun observeSettingsAndRefreshSchedule() {
        viewModelScope.launch {
            settings.collectLatest { current ->
                refreshSchedules(current)
                alarmScheduler.rescheduleAll(current)
            }
        }
    }

    fun refreshSchedules(current: AppSettings = settings.value, tryOnline: Boolean = true) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val cal = Calendar.getInstance(PrayerTimeCalculator.iraqTimeZone).apply {
                timeInMillis = now
            }
            val y1 = cal.get(Calendar.YEAR)
            val m1 = cal.get(Calendar.MONTH) + 1
            val d1 = cal.get(Calendar.DAY_OF_MONTH)
            lastCalculatedDayKey = String.format(Locale.US, "%04d-%02d-%02d", y1, m1, d1)

            val today = prayerRepo.getScheduleForDate(current, y1, m1, d1, tryOnlineSync = tryOnline)
            _todaySchedule.value = today

            cal.add(Calendar.DAY_OF_MONTH, 1)
            val tomorrow = prayerRepo.getScheduleForDate(
                current,
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH),
                tryOnlineSync = false
            )
            _tomorrowSchedule.value = tomorrow
            _dateSummary.value = HijriCalendarHelper.getCurrentDateSummary(now)
            updateNextPrayer(now)
        }
    }

    private fun updateNextPrayer(nowMillis: Long) {
        val today = _todaySchedule.value ?: return
        val upcoming = today.entries.firstOrNull { it.epochMillis > nowMillis }
            ?: _tomorrowSchedule.value?.entries?.firstOrNull()
            ?: return
        val diff = (upcoming.epochMillis - nowMillis).coerceAtLeast(0L)
        _nextPrayer.value = NextPrayerStatus(
            prayer = upcoming,
            remainingMillis = diff,
            formattedRemaining = formatRemainingArabic(diff)
        )
    }

    fun formatRemainingForEntry(entry: PrayerTimeEntry, nowMillis: Long): String {
        val diff = entry.epochMillis - nowMillis
        return if (diff > 0) {
            "متبقي\n${formatShortRemainingArabic(diff)}"
        } else {
            val tomorrowEntry = _tomorrowSchedule.value?.entries?.firstOrNull { it.type == entry.type }
            val nextDiff = (tomorrowEntry?.epochMillis ?: (entry.epochMillis + 86_400_000L)) - nowMillis
            "غداً بعد\n${formatShortRemainingArabic(nextDiff.coerceAtLeast(0L))}"
        }
    }

    private fun formatRemainingArabic(millis: Long): String {
        val totalSecs = millis / 1000
        val hours = totalSecs / 3600
        val mins = (totalSecs % 3600) / 60
        val secs = totalSecs % 60
        return when {
            hours > 0 -> "$hours ساعة و $mins دقيقة"
            mins > 0 -> "$mins دقيقة و $secs ثانية"
            else -> "$secs ثانية"
        }
    }

    private fun formatShortRemainingArabic(millis: Long): String {
        val totalMins = (millis / 60_000L).coerceAtLeast(1L)
        val hours = totalMins / 60
        val mins = totalMins % 60
        return when {
            hours > 0 && mins > 0 -> "$hours ساعة $mins دقيقة"
            hours > 0 -> "$hours ساعة"
            else -> "$mins دقيقة"
        }
    }

    fun formattedCurrentClock(): Pair<String, String> {
        val cal = Calendar.getInstance(PrayerTimeCalculator.iraqTimeZone).apply {
            timeInMillis = _nowMillis.value
        }
        val h24 = cal.get(Calendar.HOUR_OF_DAY)
        val m = cal.get(Calendar.MINUTE)
        val period = if (h24 < 12) "ص" else "م"
        val h12 = when (val h = h24 % 12) {
            0 -> 12
            else -> h
        }
        return String.format(Locale.US, "%02d:%02d", h12, m) to period
    }

    fun getQiblaBearing(): Double {
        val s = settings.value
        return QiblaCalculator.calculateQiblaBearing(s.latitude, s.longitude)
    }

    fun getDistanceToMakkahKm(): Double {
        val s = settings.value
        return QiblaCalculator.calculateDistanceToMakkahKm(s.latitude, s.longitude)
    }

    // Settings actions
    fun selectCity(cityId: String) = viewModelScope.launch {
        settingsRepo.selectIraqiCity(cityId)
        _statusMessage.value = "تم تحديث المدينة بنجاح"
    }

    fun updateLocationFromGps() = viewModelScope.launch {
        _isUpdatingGps.value = true
        val resolved = locationHelper.fetchCurrentLocation()
        _isUpdatingGps.value = false
        if (resolved != null) {
            settingsRepo.setGpsLocation(
                cityName = resolved.cityName,
                govName = resolved.governorateName,
                latitude = resolved.latitude,
                longitude = resolved.longitude
            )
            _statusMessage.value = "تم تحديد الموقع: ${resolved.governorateName} - ${resolved.cityName}"
        } else {
            _statusMessage.value = "تعذر تحديد الموقع الجغرافي، تم الإبقاء على الموقع الحالي"
        }
    }

    fun setCalculationMethod(method: CalculationMethod) = viewModelScope.launch {
        settingsRepo.setCalculationMethod(method)
    }

    fun setAsrMadhhab(madhhab: AsrMadhhab) = viewModelScope.launch {
        settingsRepo.setAsrMadhhab(madhhab)
    }

    fun setMasterAlarmEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepo.setMasterAlarmEnabled(enabled)
    }

    fun setPrayerAlarmEnabled(type: PrayerType, enabled: Boolean) = viewModelScope.launch {
        settingsRepo.setPrayerAlarmEnabled(type, enabled)
    }

    fun setPreAthanMinutes(minutes: Int) = viewModelScope.launch {
        settingsRepo.setPreAthanMinutes(minutes)
    }

    fun setDailyRepeatEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepo.setDailyRepeatEnabled(enabled)
    }

    fun setMuadhinVoice(voice: MuadhinVoice) = viewModelScope.launch {
        settingsRepo.setMuadhinVoice(voice)
    }

    fun setAlertTone(tone: AlertTone) = viewModelScope.launch {
        settingsRepo.setAlertTone(tone)
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        settingsRepo.setThemeMode(mode)
    }

    fun setFontSizeOption(option: FontSizeOption) = viewModelScope.launch {
        settingsRepo.setFontSizeOption(option)
    }

    fun triggerTestAthan() {
        val current = settings.value
        val next = _nextPrayer.value?.prayer?.type?.arabicName ?: "الظهر"
        val intent = Intent(app, AthanPlaybackService::class.java).apply {
            action = AthanPlaybackService.ACTION_START_ATHAN
            putExtra(AthanAlarmReceiver.EXTRA_PRAYER_NAME, next)
            putExtra(AthanAlarmReceiver.EXTRA_CITY_TITLE, current.displayLocation)
            putExtra(AthanAlarmReceiver.EXTRA_MUADHIN_ID, current.muadhinVoice.id)
        }
        ContextCompat.startForegroundService(app, intent)
        _statusMessage.value = "جاري تجربة الأذان بصوت ${current.muadhinVoice.arabicName}"
    }

    fun stopTestAthan() {
        val intent = Intent(app, AthanPlaybackService::class.java).apply {
            action = AthanPlaybackService.ACTION_STOP_ATHAN
        }
        app.startService(intent)
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    // Quran actions
    fun openSurah(surahNumber: Int) = viewModelScope.launch {
        _quranUiState.value = _quranUiState.value.copy(
            selectedSurahNumber = surahNumber,
            isLoading = true,
            errorMessage = null
        )
        when (val result = quranRepo.getSurahAyahs(surahNumber)) {
            is QuranRepository.SurahResult.Loaded -> {
                _quranUiState.value = _quranUiState.value.copy(
                    ayahs = result.ayahs,
                    isLoading = false,
                    isFromCache = result.fromOfflineCache,
                    errorMessage = null
                )
            }
            is QuranRepository.SurahResult.NeedsInternet -> {
                _quranUiState.value = _quranUiState.value.copy(
                    ayahs = emptyList(),
                    isLoading = false,
                    errorMessage = result.message
                )
            }
        }
    }

    fun closeSurah() {
        _quranUiState.value = _quranUiState.value.copy(selectedSurahNumber = null)
    }

    fun selectQuranReciter(reciter: QuranReciter) {
        _quranUiState.value = _quranUiState.value.copy(selectedReciter = reciter)
        val activeSurah = audioState.value.activeQuranSurah
        if (activeSurah != null) {
            audioPlayer.playQuranSurah(activeSurah, reciter)
        }
    }

    fun playSurahAudio(surahNumber: Int) {
        audioPlayer.playQuranSurah(surahNumber, _quranUiState.value.selectedReciter)
    }

    // Tasbeeh actions
    fun incrementTasbeeh() = viewModelScope.launch {
        val (count, total, idx) = tasbeehState.value
        settingsRepo.updateTasbeeh(count + 1, total + 1, idx)
    }

    fun resetTasbeehCurrent() = viewModelScope.launch {
        val (_, total, idx) = tasbeehState.value
        settingsRepo.updateTasbeeh(0, total, idx)
    }

    fun selectTasbeehPhrase(index: Int) = viewModelScope.launch {
        val (_, total, _) = tasbeehState.value
        val safeIdx = index.coerceIn(0, AdhkarAndDuasData.tasbeehPhrases.lastIndex)
        settingsRepo.updateTasbeeh(0, total, safeIdx)
    }

    // Adhkar actions
    fun incrementDhikr(dhikrId: Int, targetCount: Int) {
        val current = _dhikrProgress.value[dhikrId] ?: 0
        if (current < targetCount) {
            _dhikrProgress.value = _dhikrProgress.value + (dhikrId to (current + 1))
        }
    }

    fun resetAllDhikr() {
        _dhikrProgress.value = emptyMap()
    }
}
