package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.HijriCalendarHelper
import com.example.model.AppSettings
import com.example.model.DailyPrayerSchedule
import com.example.model.PrayerTimeEntry
import com.example.model.PrayerType
import com.example.ui.NextPrayerStatus
import com.example.ui.components.IraqiDiyalaHeroBackground
import com.example.ui.components.PrayingSilhouetteArchCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalAthanPalette

private fun islamicArchPath(size: Size): Path {
    val w = size.width
    val h = size.height
    val archHeight = h * 0.16f
    return Path().apply {
        moveTo(0f, h)
        lineTo(0f, archHeight + w * 0.15f)
        cubicTo(
            0f, archHeight * 0.45f,
            w * 0.32f, archHeight * 0.15f,
            w * 0.5f, 0f
        )
        cubicTo(
            w * 0.68f, archHeight * 0.15f,
            w, archHeight * 0.45f,
            w, archHeight + w * 0.15f
        )
        lineTo(w, h)
        close()
    }
}

private val IslamicArchShape: Shape = object : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        return Outline.Generic(islamicArchPath(size))
    }
}

@Composable
fun HomeScreen(
    settings: AppSettings,
    schedule: DailyPrayerSchedule?,
    dateSummary: HijriCalendarHelper.DateSummary,
    clockPair: Pair<String, String>,
    nowMillis: Long,
    nextPrayer: NextPrayerStatus?,
    formatRemaining: (PrayerTimeEntry, Long) -> String,
    onOpenSettings: () -> Unit,
    onToggleMasterAlarm: (Boolean) -> Unit,
    onTogglePrayerAlarm: (PrayerType, Boolean) -> Unit,
    onChangePreAthanMinutes: (Int) -> Unit,
    onTestAthan: () -> Unit,
    onStopAthan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAthanPalette.current
    var showAlarmTestDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.backgroundTop, palette.backgroundBottom)
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 600.dp
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HERO SECTION with Iraqi Diyala Scene
            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                IraqiDiyalaHeroBackground(
                    cityLabel = settings.shortCityBadge,
                    isDark = palette.isDark,
                    modifier = Modifier.matchParentSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top action bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0x88091E2D))
                                .border(1.dp, palette.goldBorder.copy(alpha = 0.6f), CircleShape)
                                .testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "الإعدادات",
                                tint = Color.White
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Mosque,
                                    contentDescription = null,
                                    tint = palette.goldAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "أذان العراق",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 26.sp,
                                    color = Color(0xFFF6D576)
                                )
                            }
                            Text(
                                text = "الصلاة حياة .. فاحرص عليها",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF7F4EC)
                            )
                        }

                        IconButton(
                            onClick = { showAlarmTestDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0x88091E2D))
                                .border(1.dp, palette.goldBorder.copy(alpha = 0.6f), CircleShape)
                                .testTag("home_bell_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = "اختبار الأذان والتنبيهات",
                                tint = Color(0xFFF6D576)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Location Ornamental Pill
                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xCC0A1C28),
                        border = BorderStroke(1.5.dp, palette.goldBorder),
                        modifier = Modifier.testTag("home_location_pill")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 7.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFFF6D576),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = settings.displayLocation,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "التوقيت المحلي للعراق",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF6D576)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Large Live Clock
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = clockPair.first,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = clockPair.second,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFFF6D576),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Gregorian & Hijri Dates
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0x99071A26),
                        border = BorderStroke(0.8.dp, palette.goldBorder.copy(alpha = 0.45f))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${dateSummary.weekdayArabic} ${dateSummary.gregorianNumeric}  •  ${dateSummary.hijriFullArabic}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF7F4EC),
                                textAlign = TextAlign.Center
                            )
                            if (nextPrayer != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "الصلاة القادمة: ${nextPrayer.prayer.type.arabicName} • متبقي ${nextPrayer.formattedRemaining}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFF6D576),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            // 6 ARCHED PRAYER CARDS
            Spacer(modifier = Modifier.height(8.dp))
            val entries = schedule?.entries.orEmpty()
            if (entries.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    entries.forEach { entry ->
                        val isNext = nextPrayer?.prayer?.type == entry.type
                        PrayerArchCard(
                            entry = entry,
                            isNext = isNext,
                            remainingText = formatRemaining(entry, nowMillis),
                            isWide = isWide,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ALARM CONTROL PANEL ("ضبط المنبه")
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.5.dp, palette.goldBorder),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    // Header + Master Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = palette.goldAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ضبط المنبه",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.primaryText
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (settings.masterAlarmEnabled) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = palette.emeraldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = if (settings.masterAlarmEnabled) "تفعيل المنبه" else "المنبه متوقف",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (settings.masterAlarmEnabled) palette.primaryText else palette.secondaryText
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = settings.masterAlarmEnabled,
                                onCheckedChange = onToggleMasterAlarm,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = palette.emeraldAccent
                                ),
                                modifier = Modifier.testTag("master_alarm_switch")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Pre-Athan Offset Quick Selector (0, 5, 10, 15 min)
                    Text(
                        text = if (settings.preAthanMinutes > 0)
                            "تنبيه قبل الأذان بـ ${settings.preAthanMinutes} دقائق • ${if (settings.dailyRepeatEnabled) "تكرار يومي" else "مرة واحدة"}"
                        else
                            "تنبيه عند دخول وقت الأذان مباشرة • ${if (settings.dailyRepeatEnabled) "تكرار يومي" else "مرة واحدة"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.goldAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0, 5, 10, 15).forEach { mins ->
                            val selected = settings.preAthanMinutes == mins
                            FilterChip(
                                selected = selected,
                                onClick = { onChangePreAthanMinutes(mins) },
                                label = {
                                    Text(
                                        text = if (mins == 0) "بدون تنبيه مسبق" else "قبل $mins د",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.emeraldAccent.copy(alpha = 0.25f),
                                    selectedLabelColor = palette.primaryText
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = palette.goldBorder.copy(alpha = 0.4f),
                                    selectedBorderColor = palette.goldBorder
                                ),
                                modifier = Modifier.testTag("pre_athan_chip_$mins")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Individual Prayer Toggles (2 Columns)
                    val leftCol = listOf(PrayerType.FAJR, PrayerType.DHUHR, PrayerType.MAGHRIB)
                    val rightCol = listOf(PrayerType.SUNRISE, PrayerType.ASR, PrayerType.ISHA)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            leftCol.forEach { prayer ->
                                PrayerAlarmToggleRow(
                                    prayer = prayer,
                                    enabled = settings.enabledPrayers[prayer] ?: true,
                                    masterEnabled = settings.masterAlarmEnabled,
                                    onToggle = { onTogglePrayerAlarm(prayer, it) }
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rightCol.forEach { prayer ->
                                PrayerAlarmToggleRow(
                                    prayer = prayer,
                                    enabled = settings.enabledPrayers[prayer] ?: false,
                                    masterEnabled = settings.masterAlarmEnabled,
                                    onToggle = { onTogglePrayerAlarm(prayer, it) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Praying Silhouette Heritage Artwork
                    PrayingSilhouetteArchCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showAlarmTestDialog) {
        AlertDialog(
            onDismissRequest = { showAlarmTestDialog = false },
            title = { Text("اختبار الأذان والتنبيهات") },
            text = {
                Text(
                    "المؤذن المختار: ${settings.muadhinVoice.arabicName}\n" +
                        "التنبيه المسبق: ${if (settings.preAthanMinutes > 0) "${settings.preAthanMinutes} دقائق قبل الأذان" else "عند دخول الوقت"}\n" +
                        "يمكنك تشغيل الأذان الآن للتأكد من الصوت والإشعار."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onTestAthan()
                        showAlarmTestDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.emeraldAccent)
                ) {
                    Text("تشغيل الأذان الآن")
                }
            },
            dismissButton = {
                Row {
                    OutlinedButton(
                        onClick = {
                            onStopAthan()
                            showAlarmTestDialog = false
                        }
                    ) {
                        Icon(Icons.Filled.StopCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إيقاف")
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    TextButton(onClick = { showAlarmTestDialog = false }) {
                        Text("إغلاق")
                    }
                }
            }
        )
    }
}

@Composable
private fun PrayerArchCard(
    entry: PrayerTimeEntry,
    isNext: Boolean,
    remainingText: String,
    isWide: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalAthanPalette.current
    val bgBrush = if (isNext) {
        Brush.verticalGradient(
            colors = listOf(palette.activeArchGlow, palette.cardSurfaceAlt)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(palette.cardSurface, palette.cardSurfaceAlt)
        )
    }
    val borderColor = if (isNext) Color(0xFF3CE37D) else palette.goldBorder

    val icon = when (entry.type) {
        PrayerType.FAJR -> Icons.Filled.WbTwilight
        PrayerType.SUNRISE -> Icons.Filled.WbSunny
        PrayerType.DHUHR -> Icons.Filled.WbSunny
        PrayerType.ASR -> Icons.Filled.WbSunny
        PrayerType.MAGHRIB -> Icons.Filled.WbTwilight
        PrayerType.ISHA -> Icons.Filled.NightlightRound
    }
    val iconTint = when (entry.type) {
        PrayerType.FAJR -> Color(0xFF63D0FF)
        PrayerType.SUNRISE -> Color(0xFFFFD54F)
        PrayerType.DHUHR -> Color(0xFFFFC107)
        PrayerType.ASR -> Color(0xFFFFB74D)
        PrayerType.MAGHRIB -> Color(0xFFFF7043)
        PrayerType.ISHA -> Color(0xFFE0E7FF)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(IslamicArchShape)
            .background(bgBrush)
            .drawBehind {
                drawPath(
                    path = islamicArchPath(size),
                    color = borderColor,
                    style = Stroke(width = if (isNext) 4.5f else 2.5f)
                )
            }
            .padding(top = 18.dp, bottom = 10.dp, start = 2.dp, end = 2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = entry.type.arabicName,
            tint = iconTint,
            modifier = Modifier.size(if (isWide) 22.dp else 18.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = entry.type.arabicName,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = if (isWide) 13.sp else 11.sp,
                fontWeight = FontWeight.Bold
            ),
            color = palette.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = entry.formatted24,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = if (isWide) 16.sp else 13.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = palette.goldAccent,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = remainingText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (isWide) 10.sp else 8.5.sp,
                lineHeight = 11.sp
            ),
            color = if (isNext) Color(0xFF4BF28C) else palette.secondaryText,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun PrayerAlarmToggleRow(
    prayer: PrayerType,
    enabled: Boolean,
    masterEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val palette = LocalAthanPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.cardSurfaceAlt.copy(alpha = 0.85f),
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled && masterEnabled) palette.goldBorder.copy(alpha = 0.65f) else Color.Gray.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Alarm,
                    contentDescription = null,
                    tint = if (enabled && masterEnabled) palette.goldAccent else palette.secondaryText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = prayer.arabicName,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.primaryText
                )
            }
            Switch(
                checked = enabled,
                enabled = masterEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = palette.emeraldAccent
                ),
                modifier = Modifier.testTag("alarm_toggle_${prayer.name.lowercase()}")
            )
        }
    }
}
