package com.example.model

enum class PrayerType(
    val arabicName: String,
    val isObligatoryPrayer: Boolean
) {
    FAJR("الفجر", true),
    SUNRISE("الشروق", false),
    DHUHR("الظهر", true),
    ASR("العصر", true),
    MAGHRIB("المغرب", true),
    ISHA("العشاء", true)
}

enum class CalculationMethod(
    val id: String,
    val arabicName: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null,
    val aladhanId: Int
) {
    IRAQI_ENDOWMENT("iraqi", "ديوان الوقف العراقي", 18.0, 17.5, null, 3),
    UMM_AL_QURA("makkah", "أم القرى (مكة المكرمة)", 18.5, 0.0, 90, 4),
    MWL("mwl", "رابطة العالم الإسلامي", 18.0, 17.0, null, 3),
    EGYPTIAN("egypt", "الهيئة المصرية العامة", 19.5, 17.5, null, 5),
    ISNA("isna", "الجمعية الإسلامية (ISNA)", 15.0, 15.0, null, 2);

    companion object {
        fun fromId(id: String): CalculationMethod = entries.find { it.id == id } ?: IRAQI_ENDOWMENT
    }
}

enum class AsrMadhhab(val id: String, val arabicName: String, val shadowFactor: Int) {
    SHAFI("shafi", "الجمهور (الشافعي والمالكي والحنبلي)", 1),
    HANAFI("hanafi", "الحنفي", 2);

    companion object {
        fun fromId(id: String): AsrMadhhab = entries.find { it.id == id } ?: SHAFI
    }
}

enum class MuadhinVoice(
    val id: String,
    val arabicName: String,
    val description: String,
    val remoteUrl: String?
) {
    BAGHDAD(
        id = "baghdad",
        arabicName = "أذان بغداد العراقي",
        description = "مقام حجازي عراقي أصيل (يعمل بدون إنترنت)",
        remoteUrl = "https://www.islamcan.com/audio/adhan/azan1.mp3"
    ),
    MAKKAH(
        id = "makkah",
        arabicName = "أذان المسجد الحرام",
        description = "تكبيرات ونغمة الحرم المكي (يعمل بدون إنترنت)",
        remoteUrl = "https://www.islamcan.com/audio/adhan/azan2.mp3"
    ),
    AFASY(
        id = "afasy",
        arabicName = "مشاري راشد العفاسي",
        description = "تلاوة أذان هادئة وخاشعة",
        remoteUrl = "https://www.islamcan.com/audio/adhan/azan12.mp3"
    ),
    ABDULBASIT(
        id = "abdulbasit",
        arabicName = "عبد الباسط عبد الصمد",
        description = "أذان كلاسيكي مؤثر",
        remoteUrl = "https://www.islamcan.com/audio/adhan/azan6.mp3"
    );

    companion object {
        fun fromId(id: String): MuadhinVoice = entries.find { it.id == id } ?: BAGHDAD
    }
}

enum class AlertTone(
    val id: String,
    val arabicName: String
) {
    SOFT_CHIME("soft_chime", "نغمة هادئة لطيفة"),
    ISLAMIC_BELL("islamic_bell", "رنين حجازي إسلامي"),
    TAKBIR_CHIME("takbir_chime", "تنبيه صاعد مميز");

    companion object {
        fun fromId(id: String): AlertTone = entries.find { it.id == id } ?: SOFT_CHIME
    }
}

enum class ThemeMode(val id: String, val arabicName: String) {
    DARK("dark", "الوضع الليلي (الداكن)"),
    LIGHT("light", "الوضع النهاري (الفاتح)"),
    SYSTEM("system", "تلقائي حسب النظام");

    companion object {
        fun fromId(id: String): ThemeMode = entries.find { it.id == id } ?: DARK
    }
}

enum class FontSizeOption(val id: String, val arabicName: String, val scale: Float) {
    SMALL("small", "صغير", 0.90f),
    MEDIUM("medium", "متوسط", 1.00f),
    LARGE("large", "كبير", 1.15f),
    EXTRA_LARGE("xlarge", "كبير جداً", 1.30f);

    companion object {
        fun fromId(id: String): FontSizeOption = entries.find { it.id == id } ?: MEDIUM
    }
}

data class PrayerTimeEntry(
    val type: PrayerType,
    val hour24: Int,
    val minute: Int,
    val epochMillis: Long,
    val formatted24: String,
    val formatted12: String,
    val isAlarmEnabled: Boolean
)

data class DailyPrayerSchedule(
    val dateKey: String,
    val cityTitle: String,
    val latitude: Double,
    val longitude: Double,
    val entries: List<PrayerTimeEntry>,
    val isSyncedOnline: Boolean = false
)

data class AppSettings(
    val selectedCityId: String = IraqiLocations.defaultCity.id,
    val customCityName: String? = null,
    val customGovernorateName: String? = null,
    val latitude: Double = IraqiLocations.defaultCity.latitude,
    val longitude: Double = IraqiLocations.defaultCity.longitude,
    val useGpsLocation: Boolean = false,
    val calculationMethod: CalculationMethod = CalculationMethod.IRAQI_ENDOWMENT,
    val asrMadhhab: AsrMadhhab = AsrMadhhab.SHAFI,
    val masterAlarmEnabled: Boolean = true,
    val enabledPrayers: Map<PrayerType, Boolean> = mapOf(
        PrayerType.FAJR to true,
        PrayerType.SUNRISE to false,
        PrayerType.DHUHR to true,
        PrayerType.ASR to true,
        PrayerType.MAGHRIB to true,
        PrayerType.ISHA to true
    ),
    val preAthanMinutes: Int = 5, // 0, 5, 10, 15
    val dailyRepeatEnabled: Boolean = true,
    val muadhinVoice: MuadhinVoice = MuadhinVoice.BAGHDAD,
    val alertTone: AlertTone = AlertTone.SOFT_CHIME,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val fontSizeOption: FontSizeOption = FontSizeOption.MEDIUM
) {
    val displayLocation: String
        get() = if (useGpsLocation && !customCityName.isNullOrBlank()) {
            val gov = customGovernorateName?.takeIf { it.isNotBlank() } ?: "العراق"
            "$gov - $customCityName"
        } else {
            IraqiLocations.findById(selectedCityId).displayTitle
        }

    val shortCityBadge: String
        get() = if (useGpsLocation && !customCityName.isNullOrBlank()) {
            customCityName
        } else {
            IraqiLocations.findById(selectedCityId).cityAr
        }
}
