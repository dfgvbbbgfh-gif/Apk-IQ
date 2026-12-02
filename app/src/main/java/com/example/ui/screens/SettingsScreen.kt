package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.alarm.AudioPlaybackState
import com.example.model.AlertTone
import com.example.model.AppSettings
import com.example.model.AsrMadhhab
import com.example.model.CalculationMethod
import com.example.model.FontSizeOption
import com.example.model.IraqiLocations
import com.example.model.MuadhinVoice
import com.example.model.ThemeMode
import com.example.ui.theme.LocalAthanPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    audioState: AudioPlaybackState,
    isUpdatingGps: Boolean,
    canScheduleExactAlarms: Boolean,
    onSelectCity: (String) -> Unit,
    onRequestGpsLocation: () -> Unit,
    onSelectMethod: (CalculationMethod) -> Unit,
    onSelectMadhhab: (AsrMadhhab) -> Unit,
    onChangePreAthanMinutes: (Int) -> Unit,
    onToggleDailyRepeat: (Boolean) -> Unit,
    onSelectMuadhin: (MuadhinVoice) -> Unit,
    onPreviewMuadhin: (MuadhinVoice) -> Unit,
    onSelectAlertTone: (AlertTone) -> Unit,
    onPreviewAlertTone: (AlertTone) -> Unit,
    onStopAudioPreview: () -> Unit,
    onTestFullAthan: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectFontSize: (FontSizeOption) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalAthanPalette.current
    var showCityPicker by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onRequestGpsLocation()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(palette.backgroundTop, palette.backgroundBottom))
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = palette.goldAccent
                    )
                }
                Text(
                    text = "إعدادات التطبيق",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.primaryText
                )
            }

            // 1. LOCATION & IRAQI GOVERNORATE
            SettingsSectionCard(title = "الموقع والمدينة", icon = Icons.Filled.LocationOn) {
                Text(
                    text = "الموقع الحالي: ${settings.displayLocation}",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showCityPicker = !showCityPicker },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_city_picker_btn")
                    ) {
                        Text(if (showCityPicker) "إخفاء المدن" else "تغيير المدينة والمحافظة")
                    }
                    Button(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) onRequestGpsLocation()
                            else locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                        enabled = !isUpdatingGps,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.emeraldAccent),
                        modifier = Modifier.testTag("settings_gps_btn")
                    ) {
                        if (isUpdatingGps) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("GPS")
                    }
                }

                if (showCityPicker) {
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IraqiLocations.allCities.forEach { city ->
                            val selected = !settings.useGpsLocation && settings.selectedCityId == city.id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onSelectCity(city.id)
                                    showCityPicker = false
                                },
                                label = { Text(city.displayTitle, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }
            }

            // 2. PRAYER CALCULATION METHOD & MADHHAB
            SettingsSectionCard(title = "طريقة حساب مواقيت الصلاة", icon = Icons.Filled.Calculate) {
                CalculationMethod.entries.forEach { method ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectMethod(method) }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = settings.calculationMethod == method,
                            onClick = { onSelectMethod(method) }
                        )
                        Text(
                            text = method.arabicName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.primaryText
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = palette.goldBorder.copy(alpha = 0.25f))
                Text("مذهب صلاة العصر:", style = MaterialTheme.typography.titleMedium, color = palette.goldAccent)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsrMadhhab.entries.forEach { m ->
                        FilterChip(
                            selected = settings.asrMadhhab == m,
                            onClick = { onSelectMadhhab(m) },
                            label = { Text(m.arabicName, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }

            // 3. MUADHIN VOICES & ALERT TONES
            SettingsSectionCard(title = "أصوات الأذان والتنبيهات", icon = Icons.Filled.VolumeUp) {
                Text("صوت المؤذن:", style = MaterialTheme.typography.titleMedium, color = palette.goldAccent)
                Spacer(modifier = Modifier.height(6.dp))
                MuadhinVoice.entries.forEach { voice ->
                    val isSelected = settings.muadhinVoice == voice
                    val isPlayingThis = audioState.isPlaying && audioState.activePreviewLabel == voice.arabicName
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectMuadhin(voice) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            RadioButton(selected = isSelected, onClick = { onSelectMuadhin(voice) })
                            Column {
                                Text(voice.arabicName, style = MaterialTheme.typography.bodyLarge, color = palette.primaryText)
                                Text(voice.description, style = MaterialTheme.typography.labelSmall, color = palette.secondaryText)
                            }
                        }
                        IconButton(
                            onClick = {
                                if (isPlayingThis) onStopAudioPreview() else onPreviewMuadhin(voice)
                            }
                        ) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = "معاينة صوت ${voice.arabicName}",
                                tint = palette.goldAccent
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = palette.goldBorder.copy(alpha = 0.25f))
                Text("نغمة التنبيه قبل الأذان:", style = MaterialTheme.typography.titleMedium, color = palette.goldAccent)
                AlertTone.entries.forEach { tone ->
                    val isPlayingThis = audioState.isPlaying && audioState.activePreviewLabel == tone.arabicName
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectAlertTone(tone) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = settings.alertTone == tone, onClick = { onSelectAlertTone(tone) })
                            Text(tone.arabicName, style = MaterialTheme.typography.bodyLarge, color = palette.primaryText)
                        }
                        IconButton(
                            onClick = {
                                if (isPlayingThis) onStopAudioPreview() else onPreviewAlertTone(tone)
                            }
                        ) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = "معاينة ${tone.arabicName}",
                                tint = palette.goldAccent
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = palette.goldBorder.copy(alpha = 0.25f))
                Text("وقت التنبيه قبل الأذان:", style = MaterialTheme.typography.titleMedium, color = palette.goldAccent)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 5, 10, 15).forEach { mins ->
                        FilterChip(
                            selected = settings.preAthanMinutes == mins,
                            onClick = { onChangePreAthanMinutes(mins) },
                            label = { Text(if (mins == 0) "بدون مسبق" else "قبل $mins دقائق") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تكرار المنبه يومياً تلقائياً", style = MaterialTheme.typography.bodyLarge, color = palette.primaryText)
                    Switch(checked = settings.dailyRepeatEnabled, onCheckedChange = onToggleDailyRepeat)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onTestFullAthan,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.emeraldAccent),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تجربة منبه الأذان")
                    }
                    if (!canScheduleExactAlarms && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                            }
                        ) {
                            Text("تفعيل الدقة")
                        }
                    }
                }
            }

            // 4. THEME MODE
            SettingsSectionCard(title = "الوضع الليلي والنهاري", icon = Icons.Filled.Palette) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onSelectThemeMode(mode) },
                            label = { Text(mode.arabicName) },
                            modifier = Modifier.testTag("theme_chip_${mode.id}")
                        )
                    }
                }
            }

            // 5. FONT SIZE
            SettingsSectionCard(title = "التحكم بحجم الخط", icon = Icons.Filled.FormatSize) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FontSizeOption.entries.forEach { opt ->
                        FilterChip(
                            selected = settings.fontSizeOption == opt,
                            onClick = { onSelectFontSize(opt) },
                            label = { Text(opt.arabicName) },
                            modifier = Modifier.testTag("font_chip_${opt.id}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    val palette = LocalAthanPalette.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.cardSurface,
        border = BorderStroke(1.dp, palette.goldBorder.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = palette.goldAccent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, color = palette.primaryText)
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}
