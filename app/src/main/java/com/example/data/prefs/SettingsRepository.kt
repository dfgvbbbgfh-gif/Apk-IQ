package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AlertTone
import com.example.model.AppSettings
import com.example.model.AsrMadhhab
import com.example.model.CalculationMethod
import com.example.model.FontSizeOption
import com.example.model.IraqiLocations
import com.example.model.MuadhinVoice
import com.example.model.PrayerType
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "athan_iraq_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val CUSTOM_CITY = stringPreferencesKey("custom_city")
        val CUSTOM_GOV = stringPreferencesKey("custom_gov")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_MADHHAB = stringPreferencesKey("asr_madhhab")
        val MASTER_ALARM = booleanPreferencesKey("master_alarm")
        val ALARM_FAJR = booleanPreferencesKey("alarm_fajr")
        val ALARM_SUNRISE = booleanPreferencesKey("alarm_sunrise")
        val ALARM_DHUHR = booleanPreferencesKey("alarm_dhuhr")
        val ALARM_ASR = booleanPreferencesKey("alarm_asr")
        val ALARM_MAGHRIB = booleanPreferencesKey("alarm_maghrib")
        val ALARM_ISHA = booleanPreferencesKey("alarm_isha")
        val PRE_ATHAN_MINUTES = intPreferencesKey("pre_athan_minutes")
        val DAILY_REPEAT = booleanPreferencesKey("daily_repeat")
        val MUADHIN_VOICE = stringPreferencesKey("muadhin_voice")
        val ALERT_TONE = stringPreferencesKey("alert_tone")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val TASBEEH_TOTAL = intPreferencesKey("tasbeeh_total")
        val TASBEEH_PHRASE_IDX = intPreferencesKey("tasbeeh_phrase_idx")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val defaultCity = IraqiLocations.defaultCity
        AppSettings(
            selectedCityId = prefs[Keys.CITY_ID] ?: defaultCity.id,
            customCityName = prefs[Keys.CUSTOM_CITY],
            customGovernorateName = prefs[Keys.CUSTOM_GOV],
            latitude = prefs[Keys.LATITUDE] ?: defaultCity.latitude,
            longitude = prefs[Keys.LONGITUDE] ?: defaultCity.longitude,
            useGpsLocation = prefs[Keys.USE_GPS] ?: false,
            calculationMethod = CalculationMethod.fromId(prefs[Keys.CALC_METHOD] ?: CalculationMethod.IRAQI_ENDOWMENT.id),
            asrMadhhab = AsrMadhhab.fromId(prefs[Keys.ASR_MADHHAB] ?: AsrMadhhab.SHAFI.id),
            masterAlarmEnabled = prefs[Keys.MASTER_ALARM] ?: true,
            enabledPrayers = mapOf(
                PrayerType.FAJR to (prefs[Keys.ALARM_FAJR] ?: true),
                PrayerType.SUNRISE to (prefs[Keys.ALARM_SUNRISE] ?: false),
                PrayerType.DHUHR to (prefs[Keys.ALARM_DHUHR] ?: true),
                PrayerType.ASR to (prefs[Keys.ALARM_ASR] ?: true),
                PrayerType.MAGHRIB to (prefs[Keys.ALARM_MAGHRIB] ?: true),
                PrayerType.ISHA to (prefs[Keys.ALARM_ISHA] ?: true)
            ),
            preAthanMinutes = prefs[Keys.PRE_ATHAN_MINUTES] ?: 5,
            dailyRepeatEnabled = prefs[Keys.DAILY_REPEAT] ?: true,
            muadhinVoice = MuadhinVoice.fromId(prefs[Keys.MUADHIN_VOICE] ?: MuadhinVoice.BAGHDAD.id),
            alertTone = AlertTone.fromId(prefs[Keys.ALERT_TONE] ?: AlertTone.SOFT_CHIME.id),
            themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.id),
            fontSizeOption = FontSizeOption.fromId(prefs[Keys.FONT_SIZE] ?: FontSizeOption.MEDIUM.id)
        )
    }

    val tasbeehStateFlow: Flow<Triple<Int, Int, Int>> = context.dataStore.data.map { prefs ->
        Triple(
            prefs[Keys.TASBEEH_COUNT] ?: 0,
            prefs[Keys.TASBEEH_TOTAL] ?: 0,
            prefs[Keys.TASBEEH_PHRASE_IDX] ?: 0
        )
    }

    suspend fun selectIraqiCity(cityId: String) {
        val city = IraqiLocations.findById(cityId)
        context.dataStore.edit { prefs ->
            prefs[Keys.CITY_ID] = city.id
            prefs[Keys.LATITUDE] = city.latitude
            prefs[Keys.LONGITUDE] = city.longitude
            prefs[Keys.USE_GPS] = false
        }
    }

    suspend fun setGpsLocation(cityName: String, govName: String, latitude: Double, longitude: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USE_GPS] = true
            prefs[Keys.CUSTOM_CITY] = cityName
            prefs[Keys.CUSTOM_GOV] = govName
            prefs[Keys.LATITUDE] = latitude
            prefs[Keys.LONGITUDE] = longitude
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun setAsrMadhhab(madhhab: AsrMadhhab) {
        context.dataStore.edit { it[Keys.ASR_MADHHAB] = madhhab.id }
    }

    suspend fun setMasterAlarmEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASTER_ALARM] = enabled }
    }

    suspend fun setPrayerAlarmEnabled(prayerType: PrayerType, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val key = when (prayerType) {
                PrayerType.FAJR -> Keys.ALARM_FAJR
                PrayerType.SUNRISE -> Keys.ALARM_SUNRISE
                PrayerType.DHUHR -> Keys.ALARM_DHUHR
                PrayerType.ASR -> Keys.ALARM_ASR
                PrayerType.MAGHRIB -> Keys.ALARM_MAGHRIB
                PrayerType.ISHA -> Keys.ALARM_ISHA
            }
            prefs[key] = enabled
        }
    }

    suspend fun setPreAthanMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.PRE_ATHAN_MINUTES] = minutes }
    }

    suspend fun setDailyRepeatEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_REPEAT] = enabled }
    }

    suspend fun setMuadhinVoice(voice: MuadhinVoice) {
        context.dataStore.edit { it[Keys.MUADHIN_VOICE] = voice.id }
    }

    suspend fun setAlertTone(tone: AlertTone) {
        context.dataStore.edit { it[Keys.ALERT_TONE] = tone.id }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setFontSizeOption(option: FontSizeOption) {
        context.dataStore.edit { it[Keys.FONT_SIZE] = option.id }
    }

    suspend fun updateTasbeeh(count: Int, total: Int, phraseIndex: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBEEH_COUNT] = count
            prefs[Keys.TASBEEH_TOTAL] = total
            prefs[Keys.TASBEEH_PHRASE_IDX] = phraseIndex
        }
    }
}
