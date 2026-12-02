package com.example.model

data class IraqiCity(
    val id: String,
    val governorateAr: String,
    val cityAr: String,
    val cityEn: String,
    val latitude: Double,
    val longitude: Double,
    val elevationMeters: Double = 40.0
) {
    val displayTitle: String
        get() = "$governorateAr - $cityAr"
}

object IraqiLocations {
    val defaultCity = IraqiCity(
        id = "diyala_baqubah",
        governorateAr = "ديالى",
        cityAr = "بعقوبة",
        cityEn = "Baqubah",
        latitude = 33.7540,
        longitude = 44.6050,
        elevationMeters = 45.0
    )

    val allCities: List<IraqiCity> = listOf(
        defaultCity,
        IraqiCity("diyala_khalis", "ديالى", "الخالص", "Al-Khalis", 33.8350, 44.5250, 46.0),
        IraqiCity("diyala_muqdadiyah", "ديالى", "المقدادية", "Al-Muqdadiyah", 33.9786, 44.9369, 55.0),
        IraqiCity("diyala_khanaqin", "ديالى", "خانقين", "Khanaqin", 34.3489, 45.3894, 185.0),
        IraqiCity("baghdad_center", "بغداد", "بغداد", "Baghdad", 33.3152, 44.3661, 34.0),
        IraqiCity("basra_center", "البصرة", "البصرة", "Basra", 30.5085, 47.7804, 5.0),
        IraqiCity("ninawa_mosul", "نينوى", "الموصل", "Mosul", 36.3350, 43.1189, 223.0),
        IraqiCity("erbil_center", "أربيل", "أربيل", "Erbil", 36.1911, 44.0092, 412.0),
        IraqiCity("najaf_center", "النجف", "النجف الأشرف", "Najaf", 32.0000, 44.3360, 53.0),
        IraqiCity("karbala_center", "كربلاء", "كربلاء المقدسة", "Karbala", 32.6160, 44.0249, 28.0),
        IraqiCity("kirkuk_center", "كركوك", "كركوك", "Kirkuk", 35.4681, 44.3922, 350.0),
        IraqiCity("sulaymaniyah_center", "السليمانية", "السليمانية", "Sulaymaniyah", 35.5613, 45.4309, 882.0),
        IraqiCity("babil_hillah", "بابل", "الحلة", "Hillah", 32.4637, 44.4196, 30.0),
        IraqiCity("anbar_ramadi", "الأنبار", "الرمادي", "Ramadi", 33.4271, 43.2992, 50.0),
        IraqiCity("anbar_fallujah", "الأنبار", "الفلوجة", "Fallujah", 33.3491, 43.7860, 43.0),
        IraqiCity("saladin_tikrit", "صلاح الدين", "تكريت", "Tikrit", 34.6158, 43.6786, 110.0),
        IraqiCity("saladin_samarra", "صلاح الدين", "سامراء", "Samarra", 34.1959, 43.8857, 65.0),
        IraqiCity("dhikar_nasiriyah", "ذي قار", "الناصرية", "Nasiriyah", 31.0439, 46.2573, 7.0),
        IraqiCity("maysan_amarah", "ميسان", "العمارة", "Amarah", 31.8356, 47.1448, 9.0),
        IraqiCity("wasit_kut", "واسط", "الكوت", "Kut", 32.5128, 45.8182, 18.0),
        IraqiCity("qadisiyah_diwaniyah", "القادسية", "الديوانية", "Diwaniyah", 31.9929, 44.9255, 22.0),
        IraqiCity("muthanna_samawah", "المثنى", "السماوة", "Samawah", 31.3189, 45.2806, 12.0),
        IraqiCity("duhok_center", "دهوك", "دهوك", "Duhok", 36.8671, 42.9884, 565.0)
    )

    fun findById(id: String): IraqiCity =
        allCities.find { it.id == id } ?: defaultCity
}
