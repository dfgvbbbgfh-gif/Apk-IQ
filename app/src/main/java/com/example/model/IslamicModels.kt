package com.example.model

data class SurahInfo(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val ayahCount: Int,
    val isMeccan: Boolean,
    val juz: Int
)

data class AyahItem(
    val numberInSurah: Int,
    val text: String
)

enum class QuranReciter(
    val id: String,
    val arabicName: String,
    val cdnFolder: String
) {
    ALAFASY("afasy", "مشاري راشد العفاسي", "ar.alafasy"),
    ABDULBASIT("abdulbasit", "عبد الباسط عبد الصمد", "ar.abdulbasitmurattal"),
    MINSHAWI("minshawi", "محمد صديق المنشاوي", "ar.minshawi");

    fun audioUrlForSurah(surahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio-surah/128/$cdnFolder/$surahNumber.mp3"
}

enum class DhikrCategory(val arabicTitle: String) {
    MORNING("أذكار الصباح"),
    EVENING("أذكار المساء")
}

data class DhikrItem(
    val id: Int,
    val category: DhikrCategory,
    val text: String,
    val reference: String,
    val targetCount: Int
)

data class DuaItem(
    val id: Int,
    val category: String,
    val title: String,
    val arabicText: String,
    val source: String
)

data class HijriEvent(
    val hijriMonth: Int,
    val hijriDay: Int,
    val title: String,
    val description: String
)

data class HijriCalendarDay(
    val hijriDay: Int,
    val hijriMonth: Int,
    val hijriYear: Int,
    val gregorianDay: Int,
    val gregorianMonth: Int,
    val gregorianYear: Int,
    val isToday: Boolean,
    val events: List<HijriEvent> = emptyList()
)
