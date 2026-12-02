package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.AudioPlaybackState
import com.example.domain.QuranCatalog
import com.example.model.FontSizeOption
import com.example.model.QuranReciter
import com.example.model.SurahInfo
import com.example.ui.QuranUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalAthanPalette

@Composable
fun QuranScreen(
    quranState: QuranUiState,
    audioState: AudioPlaybackState,
    fontSizeOption: FontSizeOption,
    onOpenSurah: (Int) -> Unit,
    onCloseSurah: () -> Unit,
    onPlaySurahAudio: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onStopAudio: () -> Unit,
    onSeekAudio: (Int) -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAthanPalette.current
    var searchQuery by remember { mutableStateOf("") }

    if (quranState.selectedSurahNumber != null) {
        BackHandler { onCloseSurah() }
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
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            if (quranState.selectedSurahNumber == null) {
                // SURAH LIST VIEW
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = palette.goldAccent,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "القرآن الكريم",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.primaryText
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    // Reciter chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuranReciter.entries.forEach { reciter ->
                            FilterChip(
                                selected = quranState.selectedReciter == reciter,
                                onClick = { onSelectReciter(reciter) },
                                label = {
                                    Text(
                                        text = reciter.arabicName,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث باسم السورة أو رقمها...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.goldBorder,
                            unfocusedBorderColor = palette.goldBorder.copy(alpha = 0.4f),
                            focusedTextColor = palette.primaryText,
                            unfocusedTextColor = palette.primaryText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quran_search_input")
                    )
                }

                val filtered = remember(searchQuery) {
                    val q = searchQuery.trim()
                    if (q.isEmpty()) QuranCatalog.allSurahs
                    else QuranCatalog.allSurahs.filter {
                        it.arabicName.contains(q) ||
                            it.englishName.contains(q, ignoreCase = true) ||
                            it.number.toString() == q
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.number }) { surah ->
                        SurahRowCard(
                            surah = surah,
                            isPlayingThis = audioState.activeQuranSurah == surah.number && audioState.isPlaying,
                            onOpen = { onOpenSurah(surah.number) },
                            onPlay = { onPlaySurahAudio(surah.number) }
                        )
                    }
                }
            } else {
                // SURAH READER VIEW
                val surah = QuranCatalog.allSurahs.find { it.number == quranState.selectedSurahNumber }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onCloseSurah,
                            modifier = Modifier.testTag("quran_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = palette.goldAccent
                            )
                        }
                        Column {
                            Text(
                                text = "سورة ${surah?.arabicName.orEmpty()}",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.primaryText
                            )
                            Text(
                                text = "${if (surah?.isMeccan == true) "مكية" else "مدنية"} • ${surah?.ayahCount ?: 0} آية" +
                                    if (quranState.isFromCache) " • متوفرة بدون إنترنت" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.goldAccent
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            if (audioState.activeQuranSurah == quranState.selectedSurahNumber) {
                                onTogglePlayPause()
                            } else {
                                onPlaySurahAudio(quranState.selectedSurahNumber)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.emeraldAccent)
                            .testTag("quran_reader_play_button")
                    ) {
                        Icon(
                            imageVector = if (audioState.activeQuranSurah == quranState.selectedSurahNumber && audioState.isPlaying)
                                Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "استماع للتلاوة",
                            tint = Color.White
                        )
                    }
                }

                when {
                    quranState.isLoading -> {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = palette.goldAccent)
                        }
                    }
                    quranState.errorMessage != null -> {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = quranState.errorMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.secondaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    else -> {
                        val readerFontSp = (23f * fontSizeOption.scale).sp
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (quranState.selectedSurahNumber != 1 && quranState.selectedSurahNumber != 9) {
                                item {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (24f * fontSizeOption.scale).sp,
                                        color = palette.goldAccent,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                    )
                                }
                            }
                            items(quranState.ayahs, key = { it.numberInSurah }) { ayah ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = palette.cardSurface.copy(alpha = 0.85f),
                                    border = BorderStroke(0.8.dp, palette.goldBorder.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = "${ayah.text}  ﴿${ayah.numberInSurah}﴾",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = readerFontSp,
                                        lineHeight = (readerFontSp.value * 1.65f).sp,
                                        color = palette.primaryText,
                                        textAlign = TextAlign.Justify,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // STICKY AUDIO PLAYER BAR
            if (audioState.activeQuranSurah != null || audioState.isBuffering || audioState.errorMessage != null) {
                val activeSurah = QuranCatalog.allSurahs.find { it.number == audioState.activeQuranSurah }
                Surface(
                    color = palette.cardSurfaceAlt,
                    border = BorderStroke(1.dp, palette.goldBorder),
                    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (audioState.errorMessage != null) audioState.errorMessage
                                    else "تلاوة سورة ${activeSurah?.arabicName.orEmpty()} • ${quranState.selectedReciter.arabicName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.goldAccent
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (audioState.isBuffering) {
                                    CircularProgressIndicator(
                                        color = palette.goldAccent,
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else if (audioState.activeQuranSurah != null) {
                                    IconButton(onClick = onTogglePlayPause) {
                                        Icon(
                                            imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = "تشغيل أو إيقاف مؤقت",
                                            tint = palette.primaryText
                                        )
                                    }
                                }
                                IconButton(onClick = onStopAudio) {
                                    Icon(
                                        imageVector = Icons.Filled.Stop,
                                        contentDescription = "إيقاف",
                                        tint = palette.goldAccent
                                    )
                                }
                            }
                        }
                        if (audioState.durationMs > 0) {
                            Slider(
                                value = audioState.positionMs.toFloat().coerceIn(0f, audioState.durationMs.toFloat()),
                                onValueChange = { onSeekAudio(it.toInt()) },
                                valueRange = 0f..audioState.durationMs.toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = palette.goldAccent,
                                    activeTrackColor = palette.emeraldAccent
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: SurahInfo,
    isPlayingThis: Boolean,
    onOpen: () -> Unit,
    onPlay: () -> Unit
) {
    val palette = LocalAthanPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.cardSurface,
        border = BorderStroke(1.dp, palette.goldBorder.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("surah_card_${surah.number}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(palette.goldAccent.copy(alpha = 0.16f))
                ) {
                    Text(
                        text = surah.number.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldAccent
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "سورة ${surah.arabicName}",
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = palette.primaryText
                    )
                    Text(
                        text = "${if (surah.isMeccan) "مكية" else "مدنية"} • ${surah.ayahCount} آية • الجزء ${surah.juz}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondaryText
                    )
                }
            }

            IconButton(
                onClick = onPlay,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("surah_play_${surah.number}")
            ) {
                Icon(
                    imageVector = if (isPlayingThis) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "استماع لسورة ${surah.arabicName}",
                    tint = palette.goldAccent
                )
            }
        }
    }
}
